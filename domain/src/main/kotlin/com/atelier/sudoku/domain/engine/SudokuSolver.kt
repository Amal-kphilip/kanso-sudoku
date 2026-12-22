package com.atelier.sudoku.domain.engine

import kotlin.random.Random

/**
 * Bitmask-accelerated backtracking Sudoku solver and uniqueness verifier.
 * Uses Minimum Remaining Values (MRV) branching so 9x9 solve and uniqueness checks
 * typically complete in under 0.3 ms on mobile CPUs.
 */
object SudokuSolver {

    private const val ALL_DIGITS_MASK = 0x3FE // bits 1..9 set

    /**
     * Solves [puzzle] (length 81, 0 = empty) and returns a new solved 81-element IntArray,
     * or null if the grid is invalid or unsolvable.
     * If [random] is provided, candidate ordering is randomized (used during board generation).
     */
    fun solve(puzzle: IntArray, random: Random? = null): IntArray? {
        require(puzzle.size == 81) { "Expected 81 cells, got ${puzzle.size}" }
        val grid = puzzle.copyOf()
        val rowMask = IntArray(9)
        val colMask = IntArray(9)
        val boxMask = IntArray(9)

        if (!initializeMasks(grid, rowMask, colMask, boxMask)) {
            return null
        }

        val solved = backtrackSolve(grid, rowMask, colMask, boxMask, random)
        return if (solved) grid else null
    }

    /**
     * Counts valid completions of [puzzle] up to [limit] (defaults to 2).
     * Returns 0 if unsolvable, 1 if uniquely solvable, or >= 2 if ambiguous.
     */
    fun countSolutions(puzzle: IntArray, limit: Int = 2): Int {
        require(puzzle.size == 81) { "Expected 81 cells, got ${puzzle.size}" }
        require(limit >= 1) { "Limit must be >= 1" }
        val grid = puzzle.copyOf()
        val rowMask = IntArray(9)
        val colMask = IntArray(9)
        val boxMask = IntArray(9)

        if (!initializeMasks(grid, rowMask, colMask, boxMask)) {
            return 0
        }

        return backtrackCount(grid, rowMask, colMask, boxMask, limit, 0)
    }

    fun hasUniqueSolution(puzzle: IntArray): Boolean = countSolutions(puzzle, limit = 2) == 1

    private fun initializeMasks(
        grid: IntArray,
        rowMask: IntArray,
        colMask: IntArray,
        boxMask: IntArray
    ): Boolean {
        for (i in 0 until 81) {
            val v = grid[i]
            if (v == 0) continue
            if (v !in 1..9) return false
            val r = i / 9
            val c = i % 9
            val b = (r / 3) * 3 + (c / 3)
            val bit = 1 shl v
            if ((rowMask[r] and bit) != 0 ||
                (colMask[c] and bit) != 0 ||
                (boxMask[b] and bit) != 0
            ) {
                return false
            }
            rowMask[r] = rowMask[r] or bit
            colMask[c] = colMask[c] or bit
            boxMask[b] = boxMask[b] or bit
        }
        return true
    }

    private fun selectMrvCell(
        grid: IntArray,
        rowMask: IntArray,
        colMask: IntArray,
        boxMask: IntArray
    ): Pair<Int, Int> {
        var bestIdx = -1
        var bestMask = 0
        var minCount = 10

        for (i in 0 until 81) {
            if (grid[i] != 0) continue
            val r = i / 9
            val c = i % 9
            val b = (r / 3) * 3 + (c / 3)
            val avail = ALL_DIGITS_MASK and (rowMask[r] or colMask[c] or boxMask[b]).inv()
            val count = Integer.bitCount(avail)
            if (count == 0) {
                return i to 0 // Immediate dead end
            }
            if (count < minCount) {
                minCount = count
                bestIdx = i
                bestMask = avail
                if (count == 1) break
            }
        }
        return bestIdx to bestMask
    }

    private fun backtrackSolve(
        grid: IntArray,
        rowMask: IntArray,
        colMask: IntArray,
        boxMask: IntArray,
        random: Random?
    ): Boolean {
        val (idx, availMask) = selectMrvCell(grid, rowMask, colMask, boxMask)
        if (idx == -1) return true // No empty cells left -> solved!
        if (availMask == 0) return false

        val r = idx / 9
        val c = idx % 9
        val b = (r / 3) * 3 + (c / 3)

        if (random == null) {
            var mask = availMask
            while (mask != 0) {
                val bit = mask and -mask
                val digit = Integer.numberOfTrailingZeros(bit)
                mask = mask xor bit

                grid[idx] = digit
                rowMask[r] = rowMask[r] or bit
                colMask[c] = colMask[c] or bit
                boxMask[b] = boxMask[b] or bit

                if (backtrackSolve(grid, rowMask, colMask, boxMask, null)) {
                    return true
                }

                grid[idx] = 0
                rowMask[r] = rowMask[r] xor bit
                colMask[c] = colMask[c] xor bit
                boxMask[b] = boxMask[b] xor bit
            }
        } else {
            val digits = IntArray(Integer.bitCount(availMask))
            var count = 0
            var mask = availMask
            while (mask != 0) {
                val bit = mask and -mask
                digits[count++] = Integer.numberOfTrailingZeros(bit)
                mask = mask xor bit
            }
            // Fisher-Yates shuffle
            for (i in count - 1 downTo 1) {
                val j = random.nextInt(i + 1)
                val tmp = digits[i]
                digits[i] = digits[j]
                digits[j] = tmp
            }
            for (i in 0 until count) {
                val digit = digits[i]
                val bit = 1 shl digit
                grid[idx] = digit
                rowMask[r] = rowMask[r] or bit
                colMask[c] = colMask[c] or bit
                boxMask[b] = boxMask[b] or bit

                if (backtrackSolve(grid, rowMask, colMask, boxMask, random)) {
                    return true
                }

                grid[idx] = 0
                rowMask[r] = rowMask[r] xor bit
                colMask[c] = colMask[c] xor bit
                boxMask[b] = boxMask[b] xor bit
            }
        }

        return false
    }

    private fun backtrackCount(
        grid: IntArray,
        rowMask: IntArray,
        colMask: IntArray,
        boxMask: IntArray,
        limit: Int,
        foundSoFar: Int
    ): Int {
        val (idx, availMask) = selectMrvCell(grid, rowMask, colMask, boxMask)
        if (idx == -1) return foundSoFar + 1
        if (availMask == 0) return foundSoFar

        val r = idx / 9
        val c = idx % 9
        val b = (r / 3) * 3 + (c / 3)

        var total = foundSoFar
        var mask = availMask
        while (mask != 0 && total < limit) {
            val bit = mask and -mask
            val digit = Integer.numberOfTrailingZeros(bit)
            mask = mask xor bit

            grid[idx] = digit
            rowMask[r] = rowMask[r] or bit
            colMask[c] = colMask[c] or bit
            boxMask[b] = boxMask[b] or bit

            total = backtrackCount(grid, rowMask, colMask, boxMask, limit, total)

            grid[idx] = 0
            rowMask[r] = rowMask[r] xor bit
            colMask[c] = colMask[c] xor bit
            boxMask[b] = boxMask[b] xor bit
        }

        return total
    }
}
