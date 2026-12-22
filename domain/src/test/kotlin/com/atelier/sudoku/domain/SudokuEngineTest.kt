package com.atelier.sudoku.domain

import com.atelier.sudoku.domain.engine.HintAction
import com.atelier.sudoku.domain.engine.HintTechnique
import com.atelier.sudoku.domain.engine.SmartHintEngine
import com.atelier.sudoku.domain.engine.SudokuGenerator
import com.atelier.sudoku.domain.engine.SudokuSolver
import com.atelier.sudoku.domain.model.CellPosition
import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.domain.model.NotesMask
import com.atelier.sudoku.domain.model.SudokuBoard
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuEngineTest {

    @Test
    fun `solver solves canonical hard puzzle and verifies uniqueness`() {
        val puzzle = intArrayOf(
            5, 3, 0, 0, 7, 0, 0, 0, 0,
            6, 0, 0, 1, 9, 5, 0, 0, 0,
            0, 9, 8, 0, 0, 0, 0, 6, 0,
            8, 0, 0, 0, 6, 0, 0, 0, 3,
            4, 0, 0, 8, 0, 3, 0, 0, 1,
            7, 0, 0, 0, 2, 0, 0, 0, 6,
            0, 6, 0, 0, 0, 0, 2, 8, 0,
            0, 0, 0, 4, 1, 9, 0, 0, 5,
            0, 0, 0, 0, 8, 0, 0, 7, 9
        )
        val expectedSolution = intArrayOf(
            5, 3, 4, 6, 7, 8, 9, 1, 2,
            6, 7, 2, 1, 9, 5, 3, 4, 8,
            1, 9, 8, 3, 4, 2, 5, 6, 7,
            8, 5, 9, 7, 6, 1, 4, 2, 3,
            4, 2, 6, 8, 5, 3, 7, 9, 1,
            7, 1, 3, 9, 2, 4, 8, 5, 6,
            9, 6, 1, 5, 3, 7, 2, 8, 4,
            2, 8, 7, 4, 1, 9, 6, 3, 5,
            3, 4, 5, 2, 8, 6, 1, 7, 9
        )

        assertTrue(SudokuSolver.hasUniqueSolution(puzzle))
        assertEquals(1, SudokuSolver.countSolutions(puzzle, limit = 2))

        val solved = SudokuSolver.solve(puzzle)
        assertNotNull(solved)
        assertArrayEquals(expectedSolution, solved)
    }

    @Test
    fun `solver detects ambiguous multi-solution board and invalid conflicting board`() {
        val emptyGrid = IntArray(81)
        assertEquals(2, SudokuSolver.countSolutions(emptyGrid, limit = 2))
        assertFalse(SudokuSolver.hasUniqueSolution(emptyGrid))

        val conflictingGrid = IntArray(81).apply {
            this[0] = 5
            this[1] = 5 // duplicate in Row 0 & Box 0
        }
        assertEquals(0, SudokuSolver.countSolutions(conflictingGrid))
        assertNull(SudokuSolver.solve(conflictingGrid))
    }

    @Test
    fun `generator produces uniquely solvable puzzles across all difficulties`() {
        for (difficulty in Difficulty.entries) {
            val generated = SudokuGenerator.generate(difficulty = difficulty, seed = 42L + difficulty.ordinal)
            val givensArray = IntArray(81) { idx ->
                val c = generated.board.cells[idx]
                if (c.isGiven) c.value else 0
            }

            assertTrue(
                "Generated ${difficulty.name} puzzle must have a unique solution",
                SudokuSolver.hasUniqueSolution(givensArray)
            )

            val solved = SudokuSolver.solve(givensArray)
            assertNotNull(solved)
            assertEquals(generated.board.solution, solved!!.toList())

            val clueCount = givensArray.count { it != 0 }
            assertTrue(
                "Unexpected clue count $clueCount for ${difficulty.name}",
                clueCount in difficulty.minClues..(difficulty.maxClues + 4)
            )
        }
    }

    @Test
    fun `daily challenge generator is deterministic per calendar date and distinct across dates`() {
        val dec21A = SudokuGenerator.generateDailyChallenge("2026-12-21")
        val dec21B = SudokuGenerator.generateDailyChallenge("2026-12-21")
        val dec22 = SudokuGenerator.generateDailyChallenge("2026-12-22")

        assertEquals(dec21A.board.toGivensString(), dec21B.board.toGivensString())
        assertEquals(dec21A.board.toSolutionString(), dec21B.board.toSolutionString())
        assertNotEquals(dec21A.board.toGivensString(), dec22.board.toGivensString())
    }

    @Test
    fun `board auto-prunes peer pencil marks, tracks undo snapshots, and detects unit completion waves`() {
        val generated = SudokuGenerator.generate(Difficulty.EASY, seed = 101L)
        var board = generated.board

        // Find an empty cell and one of its empty peers
        val target = board.cells.first { it.isEmpty }.position
        val correctDigit = board.solution[target.index]
        val peer = board.cells.first {
            it.isEmpty && it.position != target && it.position.sharesPeerUnitWith(target)
        }.position

        // Add correctDigit as a pencil mark on peer, plus another digit
        val extraNote = if (correctDigit == 9) 1 else correctDigit + 1
        board = board.toggleNote(peer, correctDigit).toggleNote(peer, extraNote)
        assertTrue(board.cellAt(peer).hasNote(correctDigit))
        assertTrue(board.cellAt(peer).hasNote(extraNote))

        val snapshotBefore = board.snapshot()

        // Place correctDigit with autoPruneNotes = true
        val outcome = board.placeDigit(target, correctDigit, autoPruneNotes = true)
        assertTrue(outcome.changed)
        assertTrue(outcome.isValidAgainstRules)
        assertTrue(outcome.matchesSolution)
        assertFalse(
            "Auto-prune should clear placed digit note from peer cell",
            outcome.board.cellAt(peer).hasNote(correctDigit)
        )
        assertTrue(
            "Unrelated note on peer cell must remain intact",
            outcome.board.cellAt(peer).hasNote(extraNote)
        )

        // Restoring snapshot brings back original empty cell and peer notes
        val restored = outcome.board.restore(snapshotBefore)
        assertEquals(0, restored.cellAt(target).value)
        assertTrue(restored.cellAt(peer).hasNote(correctDigit))

        // Fill all cells except the very last cell of Row 0 to verify row + puzzle completion waves
        val almostSolvedGivens = generated.board.solution.toIntArray()
        val lastEmptyPos = CellPosition(0, 8)
        val lastDigit = almostSolvedGivens[lastEmptyPos.index]
        almostSolvedGivens[lastEmptyPos.index] = 0

        val almostBoard = SudokuBoard.fromPuzzleArrays(
            almostSolvedGivens,
            generated.board.solution.toIntArray()
        )
        val finalOutcome = almostBoard.placeDigit(lastEmptyPos, lastDigit, autoPruneNotes = true)
        assertTrue(finalOutcome.puzzleSolved)
        assertTrue(0 in finalOutcome.completedRows)
        assertTrue(8 in finalOutcome.completedCols)
        assertTrue(2 in finalOutcome.completedBoxes)
        assertEquals(81, finalOutcome.waveCellsFrom(lastEmptyPos).size)
    }

    @Test
    fun `smart hint engine identifies naked single, hidden single, mistake check, and box-line reduction`() {
        val solution = intArrayOf(
            5, 3, 4, 6, 7, 8, 9, 1, 2,
            6, 7, 2, 1, 9, 5, 3, 4, 8,
            1, 9, 8, 3, 4, 2, 5, 6, 7,
            8, 5, 9, 7, 6, 1, 4, 2, 3,
            4, 2, 6, 8, 5, 3, 7, 9, 1,
            7, 1, 3, 9, 2, 4, 8, 5, 6,
            9, 6, 1, 5, 3, 7, 2, 8, 4,
            2, 8, 7, 4, 1, 9, 6, 3, 5,
            3, 4, 5, 2, 8, 6, 1, 7, 9
        )

        // 1. Naked Single: leave only (0, 2) empty (solution = 4)
        val oneEmptyGivens = solution.copyOf().apply { this[2] = 0 }
        val nakedSingleBoard = SudokuBoard.fromPuzzleArrays(oneEmptyGivens, solution)
        val nakedHint = SmartHintEngine.findNextHint(nakedSingleBoard)
        assertNotNull(nakedHint)
        assertEquals(HintTechnique.NAKED_SINGLE, nakedHint!!.technique)
        assertEquals(CellPosition(0, 2), nakedHint.primaryCell)
        assertEquals(HintAction.PlaceDigit(CellPosition(0, 2), 4), nakedHint.action)

        // 2. Mistake Check: place wrong digit 9 into (0, 2)
        val mistakenBoard = nakedSingleBoard.placeDigit(CellPosition(0, 2), 9, autoPruneNotes = false).board
        val mistakeHint = SmartHintEngine.findNextHint(mistakenBoard)
        assertNotNull(mistakeHint)
        assertEquals(HintTechnique.MISTAKE_CHECK, mistakeHint!!.technique)

        // 3. Hidden Single (no Naked Singles on board):
        // Empty sparse board where Box 0 has givens at (0,0)=5, (0,1)=3, (1,0)=6, (2,2)=8,
        // and digit 9 appears in Row 0 at (0,6)=9, Row 1 at (1,4)=9, and Col 1 at (7,1)=9,
        // leaving (2,0) as the ONLY valid cell for 9 inside Box 0 while every open cell still has >= 3 candidates!
        val hiddenSinglePuzzle = IntArray(81).apply {
            // Use valid placements from `solution` above so `SudokuSolver.solve` & `solution` remain consistent
            this[0 * 9 + 0] = 5
            this[0 * 9 + 1] = 3
            this[1 * 9 + 0] = 6
            this[2 * 9 + 2] = 8
            // Block digit 9 from Row 0 (0,6)=9, Row 1 (1,4)=9, and Col 1? In `solution`, (2,1)=9!
            // Let's block Col 0 instead: in `solution`, (6,0)=9!
            this[0 * 9 + 6] = 9 // blocks (0,2)
            this[1 * 9 + 4] = 9 // blocks (1,1) and (1,2)
            this[6 * 9 + 0] = 9 // blocks (2,0) -> leaving ONLY (2,1) in Box 0 for digit 9!
        }
        val hiddenSingleBoard = SudokuBoard.fromPuzzleArrays(hiddenSinglePuzzle, solution)
        val hiddenHint = SmartHintEngine.findNextHint(hiddenSingleBoard)
        assertNotNull(hiddenHint)
        assertEquals(HintTechnique.HIDDEN_SINGLE_BOX, hiddenHint!!.technique)
        assertEquals(CellPosition(2, 1), hiddenHint.primaryCell)
        assertEquals(HintAction.PlaceDigit(CellPosition(2, 1), 9), hiddenHint.action)

        // 4. Box/Line Reduction (Pointing Pair, with zero Naked or Hidden Singles on the board):
        // Fill Box 0 except (0,1) and (0,2), leaving candidates {3, 4} confined strictly to Row 0
        // within Box 0, which eliminates 3 (and 4) from (0,3)..(0,8) along the rest of Row 0!
        val boxLinePuzzle = IntArray(81).apply {
            this[0 * 9 + 0] = 5
            this[1 * 9 + 0] = 6
            this[1 * 9 + 1] = 7
            this[1 * 9 + 2] = 2
            this[2 * 9 + 0] = 1
            this[2 * 9 + 1] = 9
            this[2 * 9 + 2] = 8
        }
        val boxLineBoard = SudokuBoard.fromPuzzleArrays(boxLinePuzzle, solution)
        val boxLineHint = SmartHintEngine.findNextHint(boxLineBoard)
        assertNotNull(boxLineHint)
        assertEquals(HintTechnique.BOX_LINE_REDUCTION, boxLineHint!!.technique)
        val elimAction = boxLineHint.action as HintAction.EliminateNotes
        assertEquals(3, elimAction.focusDigit)
        assertTrue(CellPosition(0, 3) in elimAction.eliminations.keys)

        // 5. Test NotesMask bit operations exhaustively
        var mask = NotesMask.EMPTY
        for (d in listOf(2, 5, 9)) mask = NotesMask.toggle(mask, d)
        assertEquals(listOf(2, 5, 9), NotesMask.toDigits(mask))
        mask = NotesMask.without(mask, 5)
        assertEquals(listOf(2, 9), NotesMask.toDigits(mask))
    }

    @Test
    fun `auto-fill step finder prioritizes full house, naked single, hidden single, conflict fix, and solves puzzles`() {
        val solution = intArrayOf(
            5, 3, 4, 6, 7, 8, 9, 1, 2,
            6, 7, 2, 1, 9, 5, 3, 4, 8,
            1, 9, 8, 3, 4, 2, 5, 6, 7,
            8, 5, 9, 7, 6, 1, 4, 2, 3,
            4, 2, 6, 8, 5, 3, 7, 9, 1,
            7, 1, 3, 9, 2, 4, 8, 5, 6,
            9, 6, 1, 5, 3, 7, 2, 8, 4,
            2, 8, 7, 4, 1, 9, 6, 3, 5,
            3, 4, 5, 2, 8, 6, 1, 7, 9
        )

        // 1. Full House: only (0, 2) missing in Box 1 (value = 4)
        val fullHouseGivens = solution.copyOf().apply { this[2] = 0 }
        val fullHouseBoard = SudokuBoard.fromPuzzleArrays(fullHouseGivens, solution)
        val fullHouseStep = com.atelier.sudoku.domain.engine.AutoFillStepFinder.findNextStep(fullHouseBoard)
        assertNotNull(fullHouseStep)
        assertEquals(com.atelier.sudoku.domain.engine.AutoFillTechnique.FULL_HOUSE, fullHouseStep!!.technique)
        assertEquals(CellPosition(0, 2), fullHouseStep.target)
        assertEquals(4, fullHouseStep.digit)
        assertTrue(fullHouseStep.explanation.contains("Box 1"))

        // 2. Conflict Cleanup: wrong digit 9 at (0, 2)
        val wrongBoard = fullHouseBoard.placeDigit(CellPosition(0, 2), 9, autoPruneNotes = false).board
        val fixStep = com.atelier.sudoku.domain.engine.AutoFillStepFinder.findNextStep(wrongBoard)
        assertNotNull(fixStep)
        assertEquals(com.atelier.sudoku.domain.engine.AutoFillTechnique.CORRECTION, fixStep!!.technique)
        assertEquals(0, fixStep.digit)

        // 3. Full step-by-step solve of a generated Medium puzzle
        var working = SudokuGenerator.generate(Difficulty.MEDIUM, seed = 42L).board
        var steps = 0
        while (!working.isSolved && steps < 90) {
            val step = com.atelier.sudoku.domain.engine.AutoFillStepFinder.findNextStep(working)
            assertNotNull("Expected next auto-fill step before puzzle is solved", step)
            working = if (step!!.digit == 0) {
                working.erase(step.target)
            } else {
                working.placeDigit(step.target, step.digit, autoPruneNotes = true).board
            }
            steps++
        }
        assertTrue("Auto-fill should solve the generated puzzle completely", working.isSolved)
    }
}
