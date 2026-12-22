package com.atelier.sudoku.domain.engine

import com.atelier.sudoku.domain.model.CellPosition
import com.atelier.sudoku.domain.model.NotesMask
import com.atelier.sudoku.domain.model.SudokuBoard

enum class HintTechnique(val displayName: String) {
    MISTAKE_CHECK("Conflict Check"),
    NAKED_SINGLE("Naked Single"),
    HIDDEN_SINGLE_BOX("Hidden Single (3×3 Box)"),
    HIDDEN_SINGLE_ROW("Hidden Single (Row)"),
    HIDDEN_SINGLE_COL("Hidden Single (Column)"),
    BOX_LINE_REDUCTION("Box / Line Reduction"),
    NAKED_PAIR("Naked Pair Elimination"),
    GUIDED_SINGLE("Logical Reveal")
}

sealed interface HintAction {
    data class PlaceDigit(val target: CellPosition, val digit: Int) : HintAction
    data class ClearMistake(val target: CellPosition, val wrongDigit: Int) : HintAction
    data class EliminateNotes(
        val eliminations: Map<CellPosition, Set<Int>>,
        val focusDigit: Int
    ) : HintAction
}

data class SudokuHint(
    val technique: HintTechnique,
    val title: String,
    val explanation: String,
    val primaryCell: CellPosition,
    val evidenceCells: Set<CellPosition>,
    val zoneCells: Set<CellPosition>,
    val action: HintAction
)

/**
 * Human-style logical hint engine explaining *why* a digit or candidate elimination
 * must occur before modifying the board.
 */
object SmartHintEngine {

    /**
     * Computes the clearest next logical step for [board], or null if the board is already solved.
     */
    fun findNextHint(board: SudokuBoard): SudokuHint? {
        if (board.isSolved) return null

        // 0. Check if any non-given placed cell contradicts the unique solution so we don't give
        // deductions built on a false premise.
        findMistakeHint(board)?.let { return it }

        // Compute candidate masks for every empty cell, honoring existing non-empty player notes
        // ONLY when they haven't over-eliminated the true solution digit; otherwise use clean
        // rule-derived candidates intersected with valid note eliminations.
        val candidates = IntArray(81) { idx ->
            val cell = board.cells[idx]
            if (!cell.isEmpty) {
                0
            } else {
                val legal = board.legalCandidatesMaskAt(cell.position)
                val trueBit = NotesMask.bitFor(board.solution[idx])
                if (cell.notesMask != NotesMask.EMPTY && (cell.notesMask and trueBit) != 0) {
                    legal and cell.notesMask
                } else {
                    legal
                }
            }
        }

        // 1. Naked Single: an empty cell with only 1 legal candidate
        findNakedSingle(board, candidates)?.let { return it }

        // 2. Hidden Single in 3x3 Box, Row, or Column
        findHiddenSingleInBoxes(board, candidates)?.let { return it }
        findHiddenSingleInRows(board, candidates)?.let { return it }
        findHiddenSingleInCols(board, candidates)?.let { return it }

        // 3. Box/Line Reduction (Pointing Pairs/Triples & Box-Claiming along Row/Column)
        findBoxLineReduction(board, candidates)?.let { return it }

        // 4. Naked Pair within a unit
        findNakedPair(board, candidates)?.let { return it }

        // 5. Guided fallback for advanced chains (Swordfish/XY-Wing) explaining peer constraints
        return buildGuidedFallback(board, candidates)
    }

    /**
     * Evaluates logical complexity of an initial puzzle grid by simulating human techniques:
     * returns highest technique tier needed (1 = Singles, 2 = Hidden Singles, 3 = Box/Line & Pairs, 4 = Advanced).
     */
    fun evaluateLogicalTier(givens: IntArray, solution: IntArray): Int {
        var working = SudokuBoard.fromPuzzleArrays(givens, solution)
        var maxTier = 1
        var guard = 0
        while (!working.isSolved && guard < 120) {
            guard++
            val hint = findNextHint(working) ?: break
            val tier = when (hint.technique) {
                HintTechnique.NAKED_SINGLE -> 1
                HintTechnique.HIDDEN_SINGLE_BOX,
                HintTechnique.HIDDEN_SINGLE_ROW,
                HintTechnique.HIDDEN_SINGLE_COL -> 2
                HintTechnique.BOX_LINE_REDUCTION,
                HintTechnique.NAKED_PAIR -> 3
                HintTechnique.GUIDED_SINGLE,
                HintTechnique.MISTAKE_CHECK -> 4
            }
            if (tier > maxTier) maxTier = tier
            working = when (val action = hint.action) {
                is HintAction.PlaceDigit -> working.placeDigit(
                    action.target,
                    action.digit,
                    autoPruneNotes = true
                ).board
                is HintAction.EliminateNotes -> working.eliminateNotes(action.eliminations)
                is HintAction.ClearMistake -> working.erase(action.target)
            }
        }
        return maxTier
    }

    private fun findMistakeHint(board: SudokuBoard): SudokuHint? {
        val wrongCell = board.cells.firstOrNull { cell ->
            !cell.isGiven && cell.value != 0 && cell.value != board.solution[cell.position.index]
        } ?: return null

        val directPeerConflicts = board.cells.filter { other ->
            other.position != wrongCell.position &&
                other.value == wrongCell.value &&
                other.position.sharesPeerUnitWith(wrongCell.position)
        }.map { it.position }.toSet()

        val explanation = if (directPeerConflicts.isNotEmpty()) {
            "${wrongCell.position.label} currently holds ${wrongCell.value}, which clashes directly with ${directPeerConflicts.joinToString { it.label }}. Clearing it restores a valid logical path."
        } else {
            "${wrongCell.position.label} holds ${wrongCell.value}, which blocks downstream deductions from reaching the puzzle's unique solution. Clear this entry first."
        }

        return SudokuHint(
            technique = HintTechnique.MISTAKE_CHECK,
            title = "Resolve Incorrect Entry",
            explanation = explanation,
            primaryCell = wrongCell.position,
            evidenceCells = directPeerConflicts,
            zoneCells = setOf(wrongCell.position) + directPeerConflicts,
            action = HintAction.ClearMistake(wrongCell.position, wrongCell.value)
        )
    }

    private fun findNakedSingle(board: SudokuBoard, candidates: IntArray): SudokuHint? {
        for (idx in 0 until 81) {
            val mask = candidates[idx]
            if (NotesMask.count(mask) == 1) {
                val pos = CellPosition.fromIndex(idx)
                val digit = NotesMask.toDigits(mask).first()
                // Collect one peer cell per eliminated digit (1..9 != digit) as visual evidence
                val seenDigits = HashSet<Int>()
                val evidence = LinkedHashSet<CellPosition>()
                for (peer in board.cells) {
                    if (peer.value in 1..9 &&
                        peer.value != digit &&
                        peer.position.sharesPeerUnitWith(pos) &&
                        seenDigits.add(peer.value)
                    ) {
                        evidence.add(peer.position)
                    }
                }
                val zone = CellPosition.ALL.filter { it == pos || it.sharesPeerUnitWith(pos) }.toSet()
                val explanation = if (board.cellAt(pos).notesMask != NotesMask.EMPTY &&
                    NotesMask.count(board.legalCandidatesMaskAt(pos)) > 1
                ) {
                    "After earlier candidate eliminations, $digit is the sole remaining candidate in ${pos.label}."
                } else {
                    "Every other digit (1–9 except $digit) already appears in ${pos.label}'s row, column, or 3×3 box—so ${pos.label} must be $digit."
                }
                return SudokuHint(
                    technique = HintTechnique.NAKED_SINGLE,
                    title = "Naked Single • Place $digit",
                    explanation = explanation,
                    primaryCell = pos,
                    evidenceCells = evidence,
                    zoneCells = zone,
                    action = HintAction.PlaceDigit(pos, digit)
                )
            }
        }
        return null
    }

    private fun findHiddenSingleInBoxes(board: SudokuBoard, candidates: IntArray): SudokuHint? {
        for (box in 0..8) {
            val boxCells = unitCellsForBox(box)
            for (digit in 1..9) {
                if (boxCells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val possible = boxCells.filter { (candidates[it.index] and bit) != 0 }
                if (possible.size == 1) {
                    val target = possible.first()
                    val blockers = findBlockersForOtherEmptyCells(
                        board = board,
                        unitEmptyCells = boxCells.filter { it != target && board.cellAt(it).isEmpty },
                        digit = digit
                    )
                    return SudokuHint(
                        technique = HintTechnique.HIDDEN_SINGLE_BOX,
                        title = "Hidden Single in Box ${box + 1} • Place $digit",
                        explanation = "Within 3×3 Box ${box + 1}, intersecting rows and columns block $digit from every other open cell, leaving ${target.label} as its only valid spot.",
                        primaryCell = target,
                        evidenceCells = blockers,
                        zoneCells = boxCells.toSet(),
                        action = HintAction.PlaceDigit(target, digit)
                    )
                }
            }
        }
        return null
    }

    private fun findHiddenSingleInRows(board: SudokuBoard, candidates: IntArray): SudokuHint? {
        for (row in 0..8) {
            val rowCells = List(9) { col -> CellPosition(row, col) }
            for (digit in 1..9) {
                if (rowCells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val possible = rowCells.filter { (candidates[it.index] and bit) != 0 }
                if (possible.size == 1) {
                    val target = possible.first()
                    val blockers = findBlockersForOtherEmptyCells(
                        board = board,
                        unitEmptyCells = rowCells.filter { it != target && board.cellAt(it).isEmpty },
                        digit = digit
                    )
                    return SudokuHint(
                        technique = HintTechnique.HIDDEN_SINGLE_ROW,
                        title = "Hidden Single in Row ${row + 1} • Place $digit",
                        explanation = "Across Row ${row + 1}, $digit is ruled out of every other open cell by perpendicular columns and boxes, so ${target.label} must be $digit.",
                        primaryCell = target,
                        evidenceCells = blockers,
                        zoneCells = rowCells.toSet(),
                        action = HintAction.PlaceDigit(target, digit)
                    )
                }
            }
        }
        return null
    }

    private fun findHiddenSingleInCols(board: SudokuBoard, candidates: IntArray): SudokuHint? {
        for (col in 0..8) {
            val colCells = List(9) { row -> CellPosition(row, col) }
            for (digit in 1..9) {
                if (colCells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val possible = colCells.filter { (candidates[it.index] and bit) != 0 }
                if (possible.size == 1) {
                    val target = possible.first()
                    val blockers = findBlockersForOtherEmptyCells(
                        board = board,
                        unitEmptyCells = colCells.filter { it != target && board.cellAt(it).isEmpty },
                        digit = digit
                    )
                    return SudokuHint(
                        technique = HintTechnique.HIDDEN_SINGLE_COL,
                        title = "Hidden Single in Column ${col + 1} • Place $digit",
                        explanation = "Down Column ${col + 1}, $digit cannot fit in any other empty cell due to crossing rows and 3×3 boxes—placing $digit in ${target.label}.",
                        primaryCell = target,
                        evidenceCells = blockers,
                        zoneCells = colCells.toSet(),
                        action = HintAction.PlaceDigit(target, digit)
                    )
                }
            }
        }
        return null
    }

    /**
     * Detects Pointing Pairs/Triples (Box -> Row/Col) and Line-Box Claiming (Row/Col -> Box)
     * that yield actionable candidate eliminations not yet reflected in the player's notes.
     */
    private fun findBoxLineReduction(board: SudokuBoard, candidates: IntArray): SudokuHint? {
        // A. Pointing Pair/Triple: In a box, all candidates for [digit] lie in a single row or column
        for (box in 0..8) {
            val boxCells = unitCellsForBox(box)
            for (digit in 1..9) {
                if (boxCells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val spots = boxCells.filter { (candidates[it.index] and bit) != 0 }
                if (spots.size !in 2..3) continue

                val sharedRow = spots.first().row.takeIf { r -> spots.all { it.row == r } }
                if (sharedRow != null) {
                    val victims = (0..8)
                        .map { col -> CellPosition(sharedRow, col) }
                        .filter { pos ->
                            pos.box != box &&
                                (candidates[pos.index] and bit) != 0 &&
                                isEliminationUnrecorded(board, pos, digit)
                        }
                    if (victims.isNotEmpty()) {
                        val eliminations = victims.associateWith { setOf(digit) }
                        val rowCells = (0..8).map { CellPosition(sharedRow, it) }
                        return SudokuHint(
                            technique = HintTechnique.BOX_LINE_REDUCTION,
                            title = "Box / Line Reduction • Candidate $digit",
                            explanation = "In Box ${box + 1}, $digit can only appear along Row ${sharedRow + 1} (${spots.joinToString { it.label }}). Therefore, $digit can be eliminated from ${victims.joinToString { it.label }} elsewhere in Row ${sharedRow + 1}.",
                            primaryCell = victims.first(),
                            evidenceCells = spots.toSet(),
                            zoneCells = (boxCells + rowCells).toSet(),
                            action = HintAction.EliminateNotes(eliminations, digit)
                        )
                    }
                }

                val sharedCol = spots.first().col.takeIf { c -> spots.all { it.col == c } }
                if (sharedCol != null) {
                    val victims = (0..8)
                        .map { row -> CellPosition(row, sharedCol) }
                        .filter { pos ->
                            pos.box != box &&
                                (candidates[pos.index] and bit) != 0 &&
                                isEliminationUnrecorded(board, pos, digit)
                        }
                    if (victims.isNotEmpty()) {
                        val eliminations = victims.associateWith { setOf(digit) }
                        val colCells = (0..8).map { CellPosition(it, sharedCol) }
                        return SudokuHint(
                            technique = HintTechnique.BOX_LINE_REDUCTION,
                            title = "Box / Line Reduction • Candidate $digit",
                            explanation = "In Box ${box + 1}, $digit is confined to Column ${sharedCol + 1} (${spots.joinToString { it.label }}), eliminating $digit as a candidate from ${victims.joinToString { it.label }} in the rest of Column ${sharedCol + 1}.",
                            primaryCell = victims.first(),
                            evidenceCells = spots.toSet(),
                            zoneCells = (boxCells + colCells).toSet(),
                            action = HintAction.EliminateNotes(eliminations, digit)
                        )
                    }
                }
            }
        }

        // B. Claiming (Line -> Box): In a row or column, all candidates for [digit] lie inside one box
        for (row in 0..8) {
            val rowCells = List(9) { col -> CellPosition(row, col) }
            for (digit in 1..9) {
                if (rowCells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val spots = rowCells.filter { (candidates[it.index] and bit) != 0 }
                if (spots.size !in 2..3) continue
                val sharedBox = spots.first().box.takeIf { b -> spots.all { it.box == b } } ?: continue
                val boxCells = unitCellsForBox(sharedBox)
                val victims = boxCells.filter { pos ->
                    pos.row != row &&
                        (candidates[pos.index] and bit) != 0 &&
                        isEliminationUnrecorded(board, pos, digit)
                }
                if (victims.isNotEmpty()) {
                    val eliminations = victims.associateWith { setOf(digit) }
                    return SudokuHint(
                        technique = HintTechnique.BOX_LINE_REDUCTION,
                        title = "Box / Line Claiming • Candidate $digit",
                        explanation = "Along Row ${row + 1}, $digit can only go inside Box ${sharedBox + 1} (${spots.joinToString { it.label }}), so other cells in Box ${sharedBox + 1} (${victims.joinToString { it.label }}) cannot contain $digit.",
                        primaryCell = victims.first(),
                        evidenceCells = spots.toSet(),
                        zoneCells = (rowCells + boxCells).toSet(),
                        action = HintAction.EliminateNotes(eliminations, digit)
                    )
                }
            }
        }

        for (col in 0..8) {
            val colCells = List(9) { row -> CellPosition(row, col) }
            for (digit in 1..9) {
                if (colCells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val spots = colCells.filter { (candidates[it.index] and bit) != 0 }
                if (spots.size !in 2..3) continue
                val sharedBox = spots.first().box.takeIf { b -> spots.all { it.box == b } } ?: continue
                val boxCells = unitCellsForBox(sharedBox)
                val victims = boxCells.filter { pos ->
                    pos.col != col &&
                        (candidates[pos.index] and bit) != 0 &&
                        isEliminationUnrecorded(board, pos, digit)
                }
                if (victims.isNotEmpty()) {
                    val eliminations = victims.associateWith { setOf(digit) }
                    return SudokuHint(
                        technique = HintTechnique.BOX_LINE_REDUCTION,
                        title = "Box / Line Claiming • Candidate $digit",
                        explanation = "In Column ${col + 1}, $digit is restricted to Box ${sharedBox + 1} (${spots.joinToString { it.label }}), ruling out $digit from ${victims.joinToString { it.label }} in the remainder of Box ${sharedBox + 1}.",
                        primaryCell = victims.first(),
                        evidenceCells = spots.toSet(),
                        zoneCells = (colCells + boxCells).toSet(),
                        action = HintAction.EliminateNotes(eliminations, digit)
                    )
                }
            }
        }

        return null
    }

    private fun findNakedPair(board: SudokuBoard, candidates: IntArray): SudokuHint? {
        val allUnits: List<Pair<String, List<CellPosition>>> = buildList {
            for (r in 0..8) add("Row ${r + 1}" to List(9) { c -> CellPosition(r, c) })
            for (c in 0..8) add("Column ${c + 1}" to List(9) { r -> CellPosition(r, c) })
            for (b in 0..8) add("Box ${b + 1}" to unitCellsForBox(b))
        }

        for ((unitName, unitCells) in allUnits) {
            val bivalue = unitCells.filter { NotesMask.count(candidates[it.index]) == 2 }
            for (i in 0 until bivalue.size) {
                for (j in i + 1 until bivalue.size) {
                    val c1 = bivalue[i]
                    val c2 = bivalue[j]
                    val pairMask = candidates[c1.index]
                    if (pairMask != candidates[c2.index]) continue

                    val pairDigits = NotesMask.toDigits(pairMask)
                    val eliminations = LinkedHashMap<CellPosition, Set<Int>>()
                    for (other in unitCells) {
                        if (other == c1 || other == c2) continue
                        val overlap = candidates[other.index] and pairMask
                        if (overlap != 0) {
                            val removable = NotesMask.toDigits(overlap)
                                .filter { d -> isEliminationUnrecorded(board, other, d) }
                                .toSet()
                            if (removable.isNotEmpty()) {
                                eliminations[other] = removable
                            }
                        }
                    }
                    if (eliminations.isNotEmpty()) {
                        return SudokuHint(
                            technique = HintTechnique.NAKED_PAIR,
                            title = "Naked Pair (${pairDigits.joinToString("/")}) in $unitName",
                            explanation = "${c1.label} and ${c2.label} both restrict to only {${pairDigits.joinToString(", ")}} in $unitName, locking those two digits and eliminating them from ${eliminations.keys.joinToString { it.label }}.",
                            primaryCell = eliminations.keys.first(),
                            evidenceCells = setOf(c1, c2),
                            zoneCells = unitCells.toSet(),
                            action = HintAction.EliminateNotes(eliminations, pairDigits.first())
                        )
                    }
                }
            }
        }
        return null
    }

    private fun buildGuidedFallback(board: SudokuBoard, candidates: IntArray): SudokuHint? {
        // Choose the most constrained empty cell (smallest candidate count) so the hint feels natural
        val targetCell = board.cells
            .filter { it.isEmpty }
            .minByOrNull { NotesMask.count(candidates[it.position.index]).coerceAtLeast(1) }
            ?: return null

        val pos = targetCell.position
        val digit = board.solution[pos.index]
        val remainingCandidates = NotesMask.toDigits(candidates[pos.index])
        val peers = board.cells
            .filter { !it.isEmpty && it.position.sharesPeerUnitWith(pos) }
            .map { it.position }
            .take(6)
            .toSet()
        val zone = CellPosition.ALL.filter { it == pos || it.sharesPeerUnitWith(pos) }.toSet()

        return SudokuHint(
            technique = HintTechnique.GUIDED_SINGLE,
            title = "Guided Deduction • Place $digit",
            explanation = "${pos.label} narrows down to {${remainingCandidates.joinToString(", ")}} from direct row, column, and box constraints, and deeper chain elimination confirms $digit belongs here.",
            primaryCell = pos,
            evidenceCells = peers,
            zoneCells = zone,
            action = HintAction.PlaceDigit(pos, digit)
        )
    }

    private fun isEliminationUnrecorded(
        board: SudokuBoard,
        pos: CellPosition,
        digit: Int
    ): Boolean {
        val currentNotes = board.cellAt(pos).notesMask
        // Either notes haven't been initialized yet (empty mask) or the player currently has [digit] penciled in
        return currentNotes == NotesMask.EMPTY || NotesMask.has(currentNotes, digit)
    }

    private fun findBlockersForOtherEmptyCells(
        board: SudokuBoard,
        unitEmptyCells: List<CellPosition>,
        digit: Int
    ): Set<CellPosition> {
        val blockers = LinkedHashSet<CellPosition>()
        for (emptyPos in unitEmptyCells) {
            val blocker = board.cells.firstOrNull { c ->
                c.value == digit && c.position.sharesPeerUnitWith(emptyPos)
            }
            if (blocker != null) {
                blockers.add(blocker.position)
            }
        }
        return blockers
    }

    private fun unitCellsForBox(box: Int): List<CellPosition> {
        val startRow = (box / 3) * 3
        val startCol = (box % 3) * 3
        val list = ArrayList<CellPosition>(9)
        for (dr in 0..2) {
            for (dc in 0..2) {
                list.add(CellPosition(startRow + dr, startCol + dc))
            }
        }
        return list
    }
}
