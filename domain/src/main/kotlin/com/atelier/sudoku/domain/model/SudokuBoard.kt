package com.atelier.sudoku.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class BoardSnapshot(
    val values: List<Int>,
    val notesMasks: List<Int>
)

data class PlacementOutcome(
    val board: SudokuBoard,
    val changed: Boolean,
    val isValidAgainstRules: Boolean,
    val matchesSolution: Boolean,
    val completedRows: Set<Int> = emptySet(),
    val completedCols: Set<Int> = emptySet(),
    val completedBoxes: Set<Int> = emptySet(),
    val puzzleSolved: Boolean = false
) {
    /**
     * Computes all cell positions participating in any newly completed unit wave,
     * ordered by Manhattan distance from [origin] for a smooth staggered ripple.
     */
    fun waveCellsFrom(origin: CellPosition): List<CellPosition> {
        if (puzzleSolved) {
            return CellPosition.ALL.sortedBy {
                kotlin.math.abs(it.row - origin.row) + kotlin.math.abs(it.col - origin.col)
            }
        }
        if (completedRows.isEmpty() && completedCols.isEmpty() && completedBoxes.isEmpty()) {
            return emptyList()
        }
        val affected = LinkedHashSet<CellPosition>()
        for (pos in CellPosition.ALL) {
            if (pos.row in completedRows || pos.col in completedCols || pos.box in completedBoxes) {
                affected.add(pos)
            }
        }
        return affected.sortedBy {
            kotlin.math.abs(it.row - origin.row) + kotlin.math.abs(it.col - origin.col)
        }
    }
}

@Serializable
data class SudokuBoard(
    val cells: List<Cell>,
    val solution: List<Int>
) {
    init {
        require(cells.size == 81) { "SudokuBoard requires 81 cells, got ${cells.size}" }
        require(solution.size == 81) { "SudokuBoard requires 81 solution entries, got ${solution.size}" }
    }

    fun cellAt(row: Int, col: Int): Cell = cells[row * 9 + col]
    fun cellAt(position: CellPosition): Cell = cells[position.index]

    val isSolved: Boolean
        get() = cells.all { cell ->
            cell.value != 0 && !cell.isConflict && cell.value == solution[cell.position.index]
        }

    val filledCount: Int
        get() = cells.count { it.value != 0 && !it.isConflict }

    val givenCount: Int
        get() = cells.count { it.isGiven }

    val progress: Float
        get() {
            val totalToFill = (81 - givenCount).coerceAtLeast(1)
            val playerCorrectOrValid = cells.count { !it.isGiven && it.value != 0 && !it.isConflict }
            return (playerCorrectOrValid.toFloat() / totalToFill.toFloat()).coerceIn(0f, 1f)
        }

    /**
     * Remaining placements needed for [digit] (0..9). Once 9 valid (non-conflicting) instances
     * of [digit] are on the board, returns 0 so the keypad can dim the digit.
     */
    fun remainingCountForDigit(digit: Int): Int {
        val placedValid = cells.count { it.value == digit && !it.isConflict }
        return (9 - placedValid).coerceAtLeast(0)
    }

    fun isDigitComplete(digit: Int): Boolean = remainingCountForDigit(digit) == 0

    fun isRowSolved(row: Int): Boolean {
        var mask = 0
        for (c in 0..8) {
            val cell = cellAt(row, c)
            if (cell.value == 0 || cell.isConflict) return false
            mask = mask or (1 shl cell.value)
        }
        return mask == 0x3FE
    }

    fun isColSolved(col: Int): Boolean {
        var mask = 0
        for (r in 0..8) {
            val cell = cellAt(r, col)
            if (cell.value == 0 || cell.isConflict) return false
            mask = mask or (1 shl cell.value)
        }
        return mask == 0x3FE
    }

    fun isBoxSolved(box: Int): Boolean {
        val startRow = (box / 3) * 3
        val startCol = (box % 3) * 3
        var mask = 0
        for (dr in 0..2) {
            for (dc in 0..2) {
                val cell = cellAt(startRow + dr, startCol + dc)
                if (cell.value == 0 || cell.isConflict) return false
                mask = mask or (1 shl cell.value)
            }
        }
        return mask == 0x3FE
    }

    fun snapshot(): BoardSnapshot = BoardSnapshot(
        values = cells.map { it.value },
        notesMasks = cells.map { it.notesMask }
    )

    fun restore(snapshot: BoardSnapshot): SudokuBoard {
        val updated = cells.mapIndexed { idx, cell ->
            if (cell.isGiven) {
                cell
            } else {
                cell.copy(
                    value = snapshot.values[idx],
                    notesMask = snapshot.notesMasks[idx]
                )
            }
        }
        return withRecomputedConflicts(updated)
    }

    /**
     * Places [digit] (1..9) at [position]. If the cell already holds [digit], clears it instead.
     * Auto-prunes peer pencil marks when [autoPruneNotes] is true and placement is conflict-free.
     */
    fun placeDigit(
        position: CellPosition,
        digit: Int,
        autoPruneNotes: Boolean
    ): PlacementOutcome {
        require(digit in 1..9) { "Digit must be 1..9" }
        val current = cellAt(position)
        if (current.isGiven) {
            return PlacementOutcome(
                board = this,
                changed = false,
                isValidAgainstRules = true,
                matchesSolution = true
            )
        }

        // Tapping the same digit already placed clears the cell cleanly
        if (current.value == digit) {
            val erasedBoard = erase(position)
            return PlacementOutcome(
                board = erasedBoard,
                changed = true,
                isValidAgainstRules = true,
                matchesSolution = true
            )
        }

        val rowWasSolved = isRowSolved(position.row)
        val colWasSolved = isColSolved(position.col)
        val boxWasSolved = isBoxSolved(position.box)

        val peerHasSameDigit = cells.any { peer ->
            peer.position != position &&
                peer.position.sharesPeerUnitWith(position) &&
                peer.value == digit
        }
        val matchesSolution = solution[position.index] == digit

        val mutableCells = cells.map { cell ->
            when {
                cell.position == position -> cell.copy(
                    value = digit,
                    notesMask = NotesMask.EMPTY
                )
                autoPruneNotes &&
                    !peerHasSameDigit &&
                    matchesSolution &&
                    cell.isEmpty &&
                    cell.position.sharesPeerUnitWith(position) -> {
                    cell.copy(notesMask = NotesMask.without(cell.notesMask, digit))
                }
                else -> cell
            }
        }

        val nextBoard = withRecomputedConflicts(mutableCells)

        val newlyCompletedRows = if (!rowWasSolved && nextBoard.isRowSolved(position.row)) {
            setOf(position.row)
        } else emptySet()
        val newlyCompletedCols = if (!colWasSolved && nextBoard.isColSolved(position.col)) {
            setOf(position.col)
        } else emptySet()
        val newlyCompletedBoxes = if (!boxWasSolved && nextBoard.isBoxSolved(position.box)) {
            setOf(position.box)
        } else emptySet()

        return PlacementOutcome(
            board = nextBoard,
            changed = true,
            isValidAgainstRules = !peerHasSameDigit,
            matchesSolution = matchesSolution,
            completedRows = newlyCompletedRows,
            completedCols = newlyCompletedCols,
            completedBoxes = newlyCompletedBoxes,
            puzzleSolved = nextBoard.isSolved
        )
    }

    fun toggleNote(position: CellPosition, digit: Int): SudokuBoard {
        require(digit in 1..9) { "Digit must be 1..9" }
        val current = cellAt(position)
        if (current.isGiven || current.value != 0) return this
        val nextCells = cells.toMutableList()
        nextCells[position.index] = current.copy(
            notesMask = NotesMask.toggle(current.notesMask, digit)
        )
        return copy(cells = nextCells)
    }

    fun eliminateNotes(eliminations: Map<CellPosition, Set<Int>>): SudokuBoard {
        if (eliminations.isEmpty()) return this
        val nextCells = cells.map { cell ->
            val digitsToRemove = eliminations[cell.position]
            if (digitsToRemove.isNullOrEmpty() || !cell.isEmpty) {
                cell
            } else {
                var mask = cell.notesMask
                // If player hasn't filled notes in this cell yet, populate legal candidates first
                // so the elimination visibly teaches the box/line or pair deduction.
                if (mask == NotesMask.EMPTY) {
                    mask = legalCandidatesMaskAt(cell.position)
                }
                for (d in digitsToRemove) {
                    mask = NotesMask.without(mask, d)
                }
                cell.copy(notesMask = mask)
            }
        }
        return copy(cells = nextCells)
    }

    fun erase(position: CellPosition): SudokuBoard {
        val current = cellAt(position)
        if (current.isGiven || (current.value == 0 && current.notesMask == NotesMask.EMPTY)) {
            return this
        }
        val nextCells = cells.toMutableList()
        nextCells[position.index] = current.copy(
            value = 0,
            notesMask = NotesMask.EMPTY,
            isConflict = false
        )
        return withRecomputedConflicts(nextCells)
    }

    /**
     * Returns 9-bit NotesMask (bits 0..8 for digits 1..9) of legal candidates at [position]
     * based on currently placed board values.
     */
    fun legalCandidatesMaskAt(position: CellPosition): Int {
        if (cellAt(position).value != 0) return NotesMask.EMPTY
        var usedMask = 0
        for (peer in cells) {
            if (peer.value in 1..9 && peer.position.sharesPeerUnitWith(position)) {
                usedMask = usedMask or NotesMask.bitFor(peer.value)
            }
        }
        return NotesMask.ALL_DIGITS and usedMask.inv()
    }

    fun toGivensString(): String = buildString(81) {
        for (cell in cells) append(if (cell.isGiven) cell.value else 0)
    }

    fun toValuesString(): String = buildString(81) {
        for (cell in cells) append(cell.value)
    }

    fun toSolutionString(): String = buildString(81) {
        for (v in solution) append(v)
    }

    fun toNotesMasks(): List<Int> = cells.map { it.notesMask }

    private fun withRecomputedConflicts(rawCells: List<Cell>): SudokuBoard {
        val recomputed = rawCells.map { cell ->
            if (cell.value == 0) {
                if (cell.isConflict) cell.copy(isConflict = false) else cell
            } else {
                val hasPeerDuplicate = rawCells.any { other ->
                    other.position != cell.position &&
                        other.value == cell.value &&
                        other.position.sharesPeerUnitWith(cell.position)
                }
                val wrongNonGiven = !cell.isGiven && cell.value != solution[cell.position.index]
                cell.copy(isConflict = hasPeerDuplicate || wrongNonGiven)
            }
        }
        return copy(cells = recomputed)
    }

    companion object {
        fun fromPuzzleArrays(givens: IntArray, solution: IntArray): SudokuBoard {
            require(givens.size == 81 && solution.size == 81)
            val cells = List(81) { idx ->
                val v = givens[idx]
                Cell(
                    position = CellPosition.fromIndex(idx),
                    value = v,
                    isGiven = v != 0,
                    notesMask = NotesMask.EMPTY,
                    isConflict = false
                )
            }
            return SudokuBoard(cells = cells, solution = solution.toList())
        }

        fun fromSerialized(
            givensString: String,
            valuesString: String,
            solutionString: String,
            notesMasks: List<Int>
        ): SudokuBoard {
            require(givensString.length == 81 && valuesString.length == 81 && solutionString.length == 81)
            val solution = List(81) { solutionString[it].digitToInt() }
            val rawCells = List(81) { idx ->
                val givenVal = givensString[idx].digitToInt()
                val curVal = valuesString[idx].digitToInt()
                val isGiven = givenVal != 0
                Cell(
                    position = CellPosition.fromIndex(idx),
                    value = if (isGiven) givenVal else curVal,
                    isGiven = isGiven,
                    notesMask = if (curVal == 0) notesMasks.getOrElse(idx) { 0 } else 0
                )
            }
            return SudokuBoard(cells = rawCells, solution = solution).let { board ->
                board.withRecomputedConflicts(board.cells)
            }
        }
    }
}
