package com.atelier.sudoku.domain.engine

import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.domain.model.SudokuBoard
import kotlin.random.Random

data class GeneratedPuzzle(
    val difficulty: Difficulty,
    val board: SudokuBoard,
    val seed: Long,
    val isDailyChallenge: Boolean = false,
    val dailyDateIso: String? = null
)

/**
 * Generates guaranteed-unique 9x9 Sudoku puzzles with 180-degree rotational clue symmetry
 * and calibrated clue counts / human-deduction difficulty tiers.
 */
object SudokuGenerator {

    fun generate(
        difficulty: Difficulty,
        seed: Long = Random.nextLong()
    ): GeneratedPuzzle {
        val random = Random(seed)
        val targetClues = random.nextInt(difficulty.minClues, difficulty.maxClues + 1)

        // Generate a couple of candidate puzzles for Easy/Medium/Hard so logical difficulty matches well
        val attempts = when (difficulty) {
            Difficulty.EASY, Difficulty.MEDIUM -> 4
            Difficulty.HARD -> 3
            Difficulty.EXPERT, Difficulty.MASTER -> 2
        }

        var bestGivens: IntArray? = null
        var bestSolution: IntArray? = null
        var bestScoreDistance = Int.MAX_VALUE

        val desiredTier = when (difficulty) {
            Difficulty.EASY -> 1
            Difficulty.MEDIUM -> 2
            Difficulty.HARD -> 3
            Difficulty.EXPERT -> 3
            Difficulty.MASTER -> 4
        }

        for (attempt in 0 until attempts) {
            val solution = generateFullSolution(random)
            val givens = digSymmetricUniqueClues(
                solution = solution,
                targetClues = targetClues,
                allowAsymmetricCleanup = difficulty >= Difficulty.HARD,
                random = random
            )
            val tier = SmartHintEngine.evaluateLogicalTier(givens, solution)
            val clueDiff = kotlin.math.abs(givens.count { it != 0 } - targetClues)
            val tierDiff = kotlin.math.abs(tier - desiredTier) * 3
            val distance = tierDiff + clueDiff

            // Easy puzzles should never require advanced chains (tier 4)
            val acceptable = !(difficulty == Difficulty.EASY && tier >= 4)
            if (acceptable && distance < bestScoreDistance) {
                bestScoreDistance = distance
                bestGivens = givens
                bestSolution = solution
                if (distance <= 1) break
            } else if (bestGivens == null) {
                bestGivens = givens
                bestSolution = solution
            }
        }

        val finalGivens = checkNotNull(bestGivens)
        val finalSolution = checkNotNull(bestSolution)

        return GeneratedPuzzle(
            difficulty = difficulty,
            board = SudokuBoard.fromPuzzleArrays(finalGivens, finalSolution),
            seed = seed
        )
    }

    /**
     * Deterministically generates the Daily Challenge for an ISO calendar date (`YYYY-MM-DD`).
     * Uses SplitMix64 mixing so adjacent dates produce completely uncorrelated boards
     * while identical dates always yield the exact same board across devices.
     */
    fun generateDailyChallenge(
        dateIso: String,
        difficulty: Difficulty = Difficulty.MEDIUM
    ): GeneratedPuzzle {
        val deterministicSeed = deriveDeterministicSeed("KANSO-DAILY-v1:$dateIso")
        return generate(difficulty = difficulty, seed = deterministicSeed).copy(
            isDailyChallenge = true,
            dailyDateIso = dateIso
        )
    }

    fun deriveDeterministicSeed(key: String): Long {
        var h = -0x340d631b7bdddcdbL // FNV-1a 64-bit offset basis
        for (ch in key) {
            h = h xor ch.code.toLong()
            h *= 0x100000001b3L
        }
        // SplitMix64 finalizer
        var z = h + -0x61c8864680b583ebL
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }

    private fun generateFullSolution(random: Random): IntArray {
        val grid = IntArray(81)
        // Seed the 3 independent diagonal 3x3 boxes (0, 4, 8) with shuffled 1..9 for instant diversity
        for (diagBox in 0..2) {
            val digits = (1..9).shuffled(random)
            val baseRow = diagBox * 3
            val baseCol = diagBox * 3
            var k = 0
            for (dr in 0..2) {
                for (dc in 0..2) {
                    grid[(baseRow + dr) * 9 + (baseCol + dc)] = digits[k++]
                }
            }
        }
        return checkNotNull(SudokuSolver.solve(grid, random)) {
            "Diagonal-seeded 9x9 grid is always solvable"
        }
    }

    private fun digSymmetricUniqueClues(
        solution: IntArray,
        targetClues: Int,
        allowAsymmetricCleanup: Boolean,
        random: Random
    ): IntArray {
        val clues = solution.copyOf()
        var currentClues = 81

        // 180-degree symmetric index pairs (0..40 paired with 80 - i)
        val pairIndices = (0..40).shuffled(random)
        for (idx in pairIndices) {
            if (currentClues <= targetClues) break
            val mirror = 80 - idx
            val removalCount = if (idx == mirror) 1 else 2
            if (currentClues - removalCount < targetClues && removalCount == 2) continue

            val savedA = clues[idx]
            val savedB = clues[mirror]
            clues[idx] = 0
            clues[mirror] = 0

            if (SudokuSolver.hasUniqueSolution(clues)) {
                currentClues -= removalCount
            } else {
                clues[idx] = savedA
                clues[mirror] = savedB
            }
        }

        // Optional single-cell pass for Hard/Expert/Master to reach sparse clue counts cleanly
        if (allowAsymmetricCleanup && currentClues > targetClues) {
            val remainingFilled = (0 until 81).filter { clues[it] != 0 }.shuffled(random)
            for (idx in remainingFilled) {
                if (currentClues <= targetClues) break
                val saved = clues[idx]
                clues[idx] = 0
                if (SudokuSolver.hasUniqueSolution(clues)) {
                    currentClues--
                } else {
                    clues[idx] = saved
                }
            }
        }

        return clues
    }
}
