package com.atelier.sudoku.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Difficulty(
    val label: String,
    val subtitle: String,
    val minClues: Int,
    val maxClues: Int
) {
    EASY(
        label = "Easy",
        subtitle = "Mostly single candidates",
        minClues = 40,
        maxClues = 44
    ),
    MEDIUM(
        label = "Medium",
        subtitle = "Hidden singles",
        minClues = 34,
        maxClues = 37
    ),
    HARD(
        label = "Hard",
        subtitle = "Pointing pairs and box/line tricks",
        minClues = 29,
        maxClues = 32
    ),
    EXPERT(
        label = "Expert",
        subtitle = "Few clues, layered logic",
        minClues = 25,
        maxClues = 28
    ),
    MASTER(
        label = "Master",
        subtitle = "Fewest clues, hardest logic",
        minClues = 22,
        maxClues = 25
    );
}
