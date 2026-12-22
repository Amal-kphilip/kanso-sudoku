package com.atelier.sudoku.domain.engine

import com.atelier.sudoku.domain.model.CellPosition
import com.atelier.sudoku.domain.model.NotesMask
import com.atelier.sudoku.domain.model.SudokuBoard

enum class AutoFillTechnique(val label: String) {
    CORRECTION("Fix conflict"),
    FULL_HOUSE("Last free cell"),
    NAKED_SINGLE("Naked single"),
    HIDDEN_SINGLE("Hidden single"),
    DEDUCED("Deduced step")
}

/**
 * A single human-explainable auto-fill step.
 * When [digit] is `0`, the step clears an incorrect entry at [target].
 */
data class AutoFillStep(
    val technique: AutoFillTechnique,
    val target: CellPosition,
    val digit: Int,
    val explanation: String,
    val highlightZone: Set<CellPosition>
)

/**
 * Rule-based human-logic step finder for Step-by-Step Auto-Fill.
 *
 * Searches in strict order of human ease:
 * 1. Conflict cleanup (if an existing wrong entry blocks valid deductions)
 * 2. Last Free Cell / Full House (only 1 empty cell left in a row, column, or 3x3 box)
 * 3. Naked Single (only 1 legal candidate remains for an empty cell)
 * 4. Hidden Single (a digit can only fit in one spot inside a row, column, or 3x3 box)
 * 5. Fallback / Deduced step (picks the most constrained cell from the unique solution)
 */
object AutoFillStepFinder {

    fun findNextStep(board: SudokuBoard): AutoFillStep? {
        if (board.isSolved) return null

        // 0. Clear any wrong player placement first so subsequent logic stays sound
        findWrongEntry(board)?.let { return it }

        // 1. Last Free Cell / Full House (Box -> Row -> Column)
        findFullHouse(board)?.let { return it }

        // Precompute legal candidate masks for empty cells
        val candidates = IntArray(81) { idx ->
            val cell = board.cells[idx]
            if (cell.isEmpty) board.legalCandidatesMaskAt(cell.position) else 0
        }

        // 2. Naked Single
        findNakedSingle(board, candidates)?.let { return it }

        // 3. Hidden Single (Box -> Row -> Column)
        findHiddenSingle(board, candidates)?.let { return it }

        // 4. Fallback / Deduced step for advanced chains
        return findDeducedFallback(board, candidates)
    }

    private fun findWrongEntry(board: SudokuBoard): AutoFillStep? {
        val wrong = board.cells.firstOrNull { cell ->
            !cell.isGiven && cell.value != 0 && cell.value != board.solution[cell.position.index]
        } ?: return null

        val pos = wrong.position
        val peers = board.cells
            .filter { it.position != pos && it.value == wrong.value && it.position.sharesPeerUnitWith(pos) }
            .map { it.position }
            .toSet()

        return AutoFillStep(
            technique = AutoFillTechnique.CORRECTION,
            target = pos,
            digit = 0,
            explanation = "Cleared conflicting ${wrong.value} at Row ${pos.row + 1}, Col ${pos.col + 1}",
            highlightZone = peers + pos
        )
    }

    private fun findFullHouse(board: SudokuBoard): AutoFillStep? {
        // Check 3x3 boxes first
        for (box in 0..8) {
            val cells = boxCells(box)
            val empty = cells.filter { board.cellAt(it).isEmpty }
            if (empty.size == 1) {
                val target = empty.first()
                val digit = board.solution[target.index]
                return AutoFillStep(
                    technique = AutoFillTechnique.FULL_HOUSE,
                    target = target,
                    digit = digit,
                    explanation = "$digit is the only missing number in Box ${box + 1}",
                    highlightZone = cells.toSet()
                )
            }
        }

        // Check rows
        for (row in 0..8) {
            val cells = rowCells(row)
            val empty = cells.filter { board.cellAt(it).isEmpty }
            if (empty.size == 1) {
                val target = empty.first()
                val digit = board.solution[target.index]
                return AutoFillStep(
                    technique = AutoFillTechnique.FULL_HOUSE,
                    target = target,
                    digit = digit,
                    explanation = "$digit is the only missing number in Row ${row + 1}",
                    highlightZone = cells.toSet()
                )
            }
        }

        // Check columns
        for (col in 0..8) {
            val cells = colCells(col)
            val empty = cells.filter { board.cellAt(it).isEmpty }
            if (empty.size == 1) {
                val target = empty.first()
                val digit = board.solution[target.index]
                return AutoFillStep(
                    technique = AutoFillTechnique.FULL_HOUSE,
                    target = target,
                    digit = digit,
                    explanation = "$digit is the only missing number in Column ${col + 1}",
                    highlightZone = cells.toSet()
                )
            }
        }

        return null
    }

    private fun findNakedSingle(board: SudokuBoard, candidates: IntArray): AutoFillStep? {
        for (idx in 0 until 81) {
            val mask = candidates[idx]
            if (NotesMask.count(mask) == 1) {
                val pos = CellPosition.fromIndex(idx)
                val digit = NotesMask.toDigits(mask).first()
                val zone = (rowCells(pos.row) + colCells(pos.col) + boxCells(pos.box)).toSet()
                return AutoFillStep(
                    technique = AutoFillTechnique.NAKED_SINGLE,
                    target = pos,
                    digit = digit,
                    explanation = "Only $digit can go in Row ${pos.row + 1}, Col ${pos.col + 1} without conflicting",
                    highlightZone = zone
                )
            }
        }
        return null
    }

    private fun findHiddenSingle(board: SudokuBoard, candidates: IntArray): AutoFillStep? {
        // 3x3 boxes
        for (box in 0..8) {
            val cells = boxCells(box)
            for (digit in 1..9) {
                if (cells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val spots = cells.filter { (candidates[it.index] and bit) != 0 }
                if (spots.size == 1) {
                    val pos = spots.first()
                    return AutoFillStep(
                        technique = AutoFillTechnique.HIDDEN_SINGLE,
                        target = pos,
                        digit = digit,
                        explanation = "$digit can only fit in Row ${pos.row + 1}, Col ${pos.col + 1} inside Box ${box + 1}",
                        highlightZone = cells.toSet()
                    )
                }
            }
        }

        // Rows
        for (row in 0..8) {
            val cells = rowCells(row)
            for (digit in 1..9) {
                if (cells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val spots = cells.filter { (candidates[it.index] and bit) != 0 }
                if (spots.size == 1) {
                    val pos = spots.first()
                    return AutoFillStep(
                        technique = AutoFillTechnique.HIDDEN_SINGLE,
                        target = pos,
                        digit = digit,
                        explanation = "$digit can only fit in Row ${pos.row + 1}, Col ${pos.col + 1} along Row ${row + 1}",
                        highlightZone = cells.toSet()
                    )
                }
            }
        }

        // Columns
        for (col in 0..8) {
            val cells = colCells(col)
            for (digit in 1..9) {
                if (cells.any { board.cellAt(it).value == digit }) continue
                val bit = NotesMask.bitFor(digit)
                val spots = cells.filter { (candidates[it.index] and bit) != 0 }
                if (spots.size == 1) {
                    val pos = spots.first()
                    return AutoFillStep(
                        technique = AutoFillTechnique.HIDDEN_SINGLE,
                        target = pos,
                        digit = digit,
                        explanation = "$digit can only fit in Row ${pos.row + 1}, Col ${pos.col + 1} down Column ${col + 1}",
                        highlightZone = cells.toSet()
                    )
                }
            }
        }

        return null
    }

    private fun findDeducedFallback(board: SudokuBoard, candidates: IntArray): AutoFillStep? {
        val targetCell = board.cells
            .filter { it.isEmpty }
            .minByOrNull { NotesMask.count(candidates[it.position.index]).coerceAtLeast(1) }
            ?: return null

        val pos = targetCell.position
        val digit = board.solution[pos.index]
        return AutoFillStep(
            technique = AutoFillTechnique.DEDUCED,
            target = pos,
            digit = digit,
            explanation = "Deduced $digit at Row ${pos.row + 1}, Col ${pos.col + 1} using advanced logic",
            highlightZone = boxCells(pos.box).toSet()
        )
    }

    private fun rowCells(row: Int): List<CellPosition> = List(9) { col -> CellPosition(row, col) }
    private fun colCells(col: Int): List<CellPosition> = List(9) { row -> CellPosition(row, col) }
    private fun boxCells(box: Int): List<CellPosition> {
        val startRow = (box / 3) * 3
        val startCol = (box % 3) * 3
        return List(9) { i -> CellPosition(startRow + i / 3, startCol + i % 3) }
    }
}
