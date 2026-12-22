package com.atelier.sudoku.audio

/**
 * Tactile audio & haptic feedback contract for Kanso Sudoku.
 * Abstracts SoundPool + Vibrator behind a clean interface for ViewModels,
 * Compose UI, Previews, and unit tests.
 */
interface FeedbackController {
    /** Soft wood/ceramic tap when focusing a cell or switching input digit. */
    fun onCellSelect()

    /**
     * Crisp marimba/kalimba pluck when placing a valid digit.
     * @param streakIndex 0-based consecutive valid placement count for subtle ascending pitch scale.
     */
    fun onValidPlacement(streakIndex: Int = 0)

    /** Muted low felt thud + gentle shake vibration on conflict or invalid placement. */
    fun onMistake()

    /** Subtle paper tick when toggling pencil marks or stepping undo/erase. */
    fun onPencilOrUndo()

    /** Warm chord chime + resonant pulse when a row, column, or 3x3 box completes. */
    fun onUnitComplete()

    /** Celebratory warm harmonic chime + crescendo haptic when the entire puzzle is solved. */
    fun onPuzzleSolved()

    /** Releases underlying audio resources when the application closes. */
    fun release() {}
}

object NoOpFeedbackController : FeedbackController {
    override fun onCellSelect() = Unit
    override fun onValidPlacement(streakIndex: Int) = Unit
    override fun onMistake() = Unit
    override fun onPencilOrUndo() = Unit
    override fun onUnitComplete() = Unit
    override fun onPuzzleSolved() = Unit
}
