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
        subtitle = "Gentle singles & clear sightlines",
        minClues = 40,
        maxClues = 44
    ),
    MEDIUM(
        label = "Medium",
        subtitle = "Balanced flow & hidden singles",
        minClues = 34,
        maxClues = 37
    ),
    HARD(
        label = "Hard",
        subtitle = "Box-line intersections & pairs",
        minClues = 29,
        maxClues = 32
    ),
    EXPERT(
        label = "Expert",
        subtitle = "Sparse clues & layered elimination",
        minClues = 25,
        maxClues = 28
    ),
    MASTER(
        label = "Master",
        subtitle = "Minimalist precision & deep logic",
        minClues = 22,
        maxClues = 25
    );
}
