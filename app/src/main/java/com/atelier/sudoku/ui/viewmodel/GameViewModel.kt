package com.atelier.sudoku.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.atelier.sudoku.audio.FeedbackController
import com.atelier.sudoku.data.preferences.UserPreferences
import com.atelier.sudoku.data.preferences.UserPreferencesRepository
import com.atelier.sudoku.data.repository.SudokuRepository
import com.atelier.sudoku.domain.engine.AutoFillStep
import com.atelier.sudoku.domain.engine.AutoFillStepFinder
import com.atelier.sudoku.domain.engine.HintAction
import com.atelier.sudoku.domain.engine.SmartHintEngine
import com.atelier.sudoku.domain.engine.SudokuGenerator
import com.atelier.sudoku.domain.engine.SudokuHint
import com.atelier.sudoku.domain.model.BoardSnapshot
import com.atelier.sudoku.domain.model.CellPosition
import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.domain.model.SudokuBoard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

enum class InputMode {
    CELL_FIRST,
    DIGIT_FIRST
}

enum class AutoFillSpeed(
    val shortLabel: String,
    val displayName: String,
    val delayMs: Long
) {
    SLOW("0.5x", "Slow", 3_000L),
    NORMAL("1x", "Normal", 1_800L),
    FAST("2x", "Fast", 800L),
    INSTANT("4x", "Instant", 250L)
}

data class AutoFillUiState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val speed: AutoFillSpeed = AutoFillSpeed.NORMAL,
    val currentStep: AutoFillStep? = null
)

data class CellAnimationSignal(
    val position: CellPosition,
    val triggerId: Long
)

data class CompletionWaveSignal(
    val orderedCells: List<CellPosition>,
    val isFullPuzzle: Boolean,
    val triggerId: Long
)

data class GameCompletionSummary(
    val won: Boolean,
    val difficulty: Difficulty,
    val isDailyChallenge: Boolean,
    val dailyDateIso: String?,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val hintsUsed: Int,
    val isNewBestTime: Boolean
)

data class GameUiState(
    val isLoading: Boolean = true,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val isDailyChallenge: Boolean = false,
    val dailyDateIso: String? = null,
    val board: SudokuBoard? = null,
    val selectedCell: CellPosition? = null,
    val lockedDigit: Int? = null,
    val inputMode: InputMode = InputMode.CELL_FIRST,
    val isNotesMode: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val mistakes: Int = 0,
    val hintsUsed: Int = 0,
    val undoDepth: Int = 0,
    val activeHint: SudokuHint? = null,
    val autoFill: AutoFillUiState = AutoFillUiState(),
    val popSignal: CellAnimationSignal? = null,
    val shakeSignal: CellAnimationSignal? = null,
    val completionWave: CompletionWaveSignal? = null,
    val completionSummary: GameCompletionSummary? = null,
    val preferences: UserPreferences = UserPreferences()
) {
    val canUndo: Boolean get() = undoDepth > 0 && !isPaused && completionSummary == null

    /**
     * Digit currently highlighted across the board (either from locked digit in Digit-First mode
     * or the value inside the selected cell).
     */
    val highlightedDigit: Int?
        get() {
            if (inputMode == InputMode.DIGIT_FIRST && lockedDigit != null) return lockedDigit
            val pos = selectedCell ?: return null
            val v = board?.cellAt(pos)?.value ?: 0
            return v.takeIf { it in 1..9 }
        }
}

private data class InternalGameState(
    val isLoading: Boolean = true,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val isDailyChallenge: Boolean = false,
    val dailyDateIso: String? = null,
    val board: SudokuBoard? = null,
    val undoStack: List<BoardSnapshot> = emptyList(),
    val selectedCell: CellPosition? = null,
    val lockedDigit: Int? = null,
    val inputMode: InputMode = InputMode.CELL_FIRST,
    val isNotesMode: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val mistakes: Int = 0,
    val hintsUsed: Int = 0,
    val validStreak: Int = 0,
    val activeHint: SudokuHint? = null,
    val autoFill: AutoFillUiState = AutoFillUiState(),
    val popSignal: CellAnimationSignal? = null,
    val shakeSignal: CellAnimationSignal? = null,
    val completionWave: CompletionWaveSignal? = null,
    val completionSummary: GameCompletionSummary? = null
)

class GameViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val sudokuRepository: SudokuRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val feedbackController: FeedbackController
) : ViewModel() {

    private val modeArg: String = savedStateHandle["mode"] ?: "new"
    private val difficultyArg: Difficulty = savedStateHandle.get<String>("difficulty")
        ?.let { runCatching { Difficulty.valueOf(it) }.getOrNull() }
        ?: Difficulty.MEDIUM
    private val dailyDateArg: String? = savedStateHandle.get<String>("dailyDate")
        ?.takeIf { it.isNotBlank() && it != "none" }

    private val internalState = MutableStateFlow(
        InternalGameState(
            difficulty = difficultyArg,
            isDailyChallenge = modeArg == "daily",
            dailyDateIso = dailyDateArg
        )
    )

    private var signalCounter = 1L
    private var timerJob: Job? = null
    private var autoFillJob: Job? = null

    val uiState: StateFlow<GameUiState> = combine(
        internalState,
        preferencesRepository.preferencesFlow
    ) { state, prefs ->
        GameUiState(
            isLoading = state.isLoading,
            difficulty = state.difficulty,
            isDailyChallenge = state.isDailyChallenge,
            dailyDateIso = state.dailyDateIso,
            board = state.board,
            selectedCell = state.selectedCell,
            lockedDigit = state.lockedDigit,
            inputMode = state.inputMode,
            isNotesMode = state.isNotesMode,
            isPaused = state.isPaused,
            elapsedSeconds = state.elapsedSeconds,
            mistakes = state.mistakes,
            hintsUsed = state.hintsUsed,
            undoDepth = state.undoStack.size,
            activeHint = state.activeHint,
            autoFill = state.autoFill,
            popSignal = state.popSignal,
            shakeSignal = state.shakeSignal,
            completionWave = state.completionWave,
            completionSummary = state.completionSummary,
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState()
    )

    init {
        initializeSession()
        startTimerLoop()
    }

    private fun initializeSession() {
        viewModelScope.launch {
            // Check SavedStateHandle quick recovery flag first (process death during active screen)
            val alreadyInitialized = savedStateHandle.get<Boolean>(KEY_SESSION_ACTIVE) == true
            if (alreadyInitialized || modeArg == "resume") {
                val saved = sudokuRepository.getSavedSession()
                if (saved != null) {
                    val restoredSelected = savedStateHandle.get<Int>(KEY_SELECTED_INDEX)
                        ?.takeIf { it in 0..80 }
                        ?.let { CellPosition.fromIndex(it) }
                    internalState.update {
                        it.copy(
                            isLoading = false,
                            difficulty = saved.difficulty,
                            isDailyChallenge = saved.isDailyChallenge,
                            dailyDateIso = saved.dailyDateIso,
                            board = saved.board,
                            undoStack = saved.undoStack,
                            selectedCell = restoredSelected,
                            elapsedSeconds = saved.elapsedSeconds,
                            mistakes = saved.mistakes,
                            hintsUsed = saved.hintsUsed
                        )
                    }
                    savedStateHandle[KEY_SESSION_ACTIVE] = true
                    return@launch
                }
            }

            // Generate a fresh puzzle or deterministic Daily Challenge off the main thread
            val generated = withContext(Dispatchers.Default) {
                if (modeArg == "daily") {
                    val dateIso = dailyDateArg ?: LocalDate.now().toString()
                    SudokuGenerator.generateDailyChallenge(
                        dateIso = dateIso,
                        difficulty = Difficulty.MEDIUM
                    )
                } else {
                    SudokuGenerator.generate(difficulty = difficultyArg)
                }
            }

            internalState.update {
                it.copy(
                    isLoading = false,
                    difficulty = generated.difficulty,
                    isDailyChallenge = generated.isDailyChallenge,
                    dailyDateIso = generated.dailyDateIso,
                    board = generated.board,
                    undoStack = emptyList(),
                    selectedCell = generated.board.cells.firstOrNull { c -> c.isEmpty }?.position,
                    elapsedSeconds = 0L,
                    mistakes = 0,
                    hintsUsed = 0,
                    validStreak = 0,
                    activeHint = null,
                    completionSummary = null
                )
            }
            savedStateHandle[KEY_SESSION_ACTIVE] = true
            persistSnapshotAsync()
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                val current = internalState.value
                if (!current.isLoading &&
                    !current.isPaused &&
                    current.board != null &&
                    current.completionSummary == null
                ) {
                    internalState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
                    if (internalState.value.elapsedSeconds % 10L == 0L) {
                        persistSnapshotAsync()
                    }
                }
            }
        }
    }

    fun onCellTapped(position: CellPosition) {
        val state = internalState.value
        val board = state.board ?: return
        if (state.isPaused || state.completionSummary != null) return

        // Automatically stop auto-fill if the player taps a cell manually
        if (state.autoFill.isActive) {
            stopAutoFill()
        }

        savedStateHandle[KEY_SELECTED_INDEX] = position.index

        if (state.inputMode == InputMode.DIGIT_FIRST && state.lockedDigit != null) {
            val digit = state.lockedDigit
            if (board.isDigitComplete(digit) && board.cellAt(position).value != digit) {
                feedbackController.onCellSelect()
                internalState.update { it.copy(selectedCell = position, activeHint = null) }
                return
            }
            internalState.update { it.copy(selectedCell = position, activeHint = null) }
            applyDigitToCell(position, digit)
        } else {
            feedbackController.onCellSelect()
            internalState.update { it.copy(selectedCell = position, activeHint = null) }
        }
    }

    fun onDigitTapped(digit: Int) {
        val state = internalState.value
        val board = state.board ?: return
        if (state.isPaused || state.completionSummary != null) return

        if (state.autoFill.isActive) {
            stopAutoFill()
        }

        if (state.inputMode == InputMode.DIGIT_FIRST) {
            feedbackController.onCellSelect()
            val nextLock = if (state.lockedDigit == digit) null else digit
            internalState.update { it.copy(lockedDigit = nextLock, activeHint = null) }
            return
        }

        val target = state.selectedCell ?: return
        if (board.cellAt(target).isGiven) {
            feedbackController.onCellSelect()
            return
        }
        applyDigitToCell(target, digit)
    }

    fun toggleInputMode() {
        feedbackController.onCellSelect()
        internalState.update { state ->
            val nextMode = if (state.inputMode == InputMode.CELL_FIRST) {
                InputMode.DIGIT_FIRST
            } else {
                InputMode.CELL_FIRST
            }
            val defaultLock = if (nextMode == InputMode.DIGIT_FIRST) {
                val selectedVal = state.selectedCell?.let { state.board?.cellAt(it)?.value }
                selectedVal?.takeIf { it in 1..9 }
                    ?: (1..9).firstOrNull { d -> state.board?.isDigitComplete(d) == false }
            } else null
            state.copy(inputMode = nextMode, lockedDigit = defaultLock)
        }
    }

    fun toggleNotesMode() {
        feedbackController.onPencilOrUndo()
        internalState.update { it.copy(isNotesMode = !it.isNotesMode) }
    }

    fun onUndo() {
        val state = internalState.value
        val board = state.board ?: return
        if (state.isPaused || state.completionSummary != null || state.undoStack.isEmpty()) return

        if (state.autoFill.isActive) {
            stopAutoFill()
        }

        feedbackController.onPencilOrUndo()
        val lastSnapshot = state.undoStack.last()
        val restored = board.restore(lastSnapshot)
        internalState.update {
            it.copy(
                board = restored,
                undoStack = it.undoStack.dropLast(1),
                activeHint = null
            )
        }
        persistSnapshotAsync()
    }

    fun onErase() {
        val state = internalState.value
        val board = state.board ?: return
        val target = state.selectedCell ?: return
        if (state.isPaused || state.completionSummary != null) return

        if (state.autoFill.isActive) {
            stopAutoFill()
        }

        val cell = board.cellAt(target)
        if (cell.isGiven || (cell.value == 0 && !cell.hasNotes)) return

        feedbackController.onPencilOrUndo()
        val snapshot = board.snapshot()
        val nextBoard = board.erase(target)
        internalState.update {
            it.copy(
                board = nextBoard,
                undoStack = it.undoStack + snapshot,
                activeHint = null
            )
        }
        persistSnapshotAsync()
    }

    /**
     * Two-stage Smart Hint:
     * 1. First tap computes the logical explanation and highlights the target + evidence cells.
     * 2. Tapping "Apply Hint" (or tapping Hint again while shown) executes the deduced step.
     */
    fun onRequestOrApplyHint() {
        val state = internalState.value
        val board = state.board ?: return
        if (state.isPaused || state.completionSummary != null) return

        if (state.autoFill.isActive) {
            stopAutoFill()
        }

        val existingHint = state.activeHint
        if (existingHint != null) {
            applyActiveHint(existingHint)
            return
        }

        val hint = SmartHintEngine.findNextHint(board) ?: return
        feedbackController.onCellSelect()
        internalState.update {
            it.copy(
                selectedCell = hint.primaryCell,
                hintsUsed = it.hintsUsed + 1,
                activeHint = hint
            )
        }
        persistSnapshotAsync()
    }

    fun dismissHint() {
        internalState.update { it.copy(activeHint = null) }
    }

    fun applyActiveHint(hint: SudokuHint) {
        val state = internalState.value
        val board = state.board ?: return
        if (state.isPaused || state.completionSummary != null) return

        internalState.update { it.copy(activeHint = null, selectedCell = hint.primaryCell) }
        when (val action = hint.action) {
            is HintAction.PlaceDigit -> {
                placeValueInternal(action.target, action.digit, forceValueMode = true)
            }
            is HintAction.ClearMistake -> {
                feedbackController.onPencilOrUndo()
                val snap = board.snapshot()
                internalState.update {
                    it.copy(
                        board = board.erase(action.target),
                        undoStack = it.undoStack + snap
                    )
                }
                persistSnapshotAsync()
            }
            is HintAction.EliminateNotes -> {
                feedbackController.onPencilOrUndo()
                val snap = board.snapshot()
                internalState.update {
                    it.copy(
                        board = board.eliminateNotes(action.eliminations),
                        undoStack = it.undoStack + snap,
                        popSignal = CellAnimationSignal(hint.primaryCell, ++signalCounter)
                    )
                }
                persistSnapshotAsync()
            }
        }
    }

    // ---------------- Interactive Step-by-Step Auto-Fill ----------------

    fun onToggleAutoFill() {
        val state = internalState.value
        if (state.autoFill.isActive) {
            stopAutoFill()
        } else {
            startAutoFill()
        }
    }

    fun startAutoFill() {
        val state = internalState.value
        val board = state.board ?: return
        if (state.isPaused || state.completionSummary != null || board.isSolved) return

        autoFillJob?.cancel()
        internalState.update {
            it.copy(
                activeHint = null,
                autoFill = it.autoFill.copy(
                    isActive = true,
                    isPaused = false,
                    currentStep = null
                )
            )
        }
        launchAutoFillLoop(executeImmediately = true)
    }

    fun toggleAutoFillPause() {
        val current = internalState.value.autoFill
        if (!current.isActive) return
        val nextPaused = !current.isPaused
        internalState.update {
            it.copy(autoFill = it.autoFill.copy(isPaused = nextPaused))
        }
        if (nextPaused) {
            autoFillJob?.cancel()
        } else {
            launchAutoFillLoop(executeImmediately = true)
        }
    }

    fun stepAutoFillNext() {
        val state = internalState.value
        if (!state.autoFill.isActive || state.isPaused || state.completionSummary != null) return

        autoFillJob?.cancel()
        viewModelScope.launch {
            val shouldContinue = executeSingleAutoFillStep()
            val after = internalState.value.autoFill
            if (shouldContinue && after.isActive && !after.isPaused) {
                launchAutoFillLoop(executeImmediately = false)
            }
        }
    }

    fun selectAutoFillSpeed(speed: AutoFillSpeed) {
        internalState.update {
            it.copy(autoFill = it.autoFill.copy(speed = speed))
        }
    }

    fun toggleAutoFillSpeed() {
        val speeds = AutoFillSpeed.entries
        val current = internalState.value.autoFill.speed
        val next = speeds[(speeds.indexOf(current) + 1) % speeds.size]
        selectAutoFillSpeed(next)
    }

    fun stopAutoFill() {
        autoFillJob?.cancel()
        autoFillJob = null
        internalState.update {
            if (!it.autoFill.isActive && it.autoFill.currentStep == null) {
                it
            } else {
                it.copy(
                    autoFill = AutoFillUiState(speed = it.autoFill.speed)
                )
            }
        }
    }

    private fun launchAutoFillLoop(executeImmediately: Boolean) {
        autoFillJob?.cancel()
        autoFillJob = viewModelScope.launch {
            if (executeImmediately) {
                val keepGoing = executeSingleAutoFillStep()
                if (!keepGoing) return@launch
            }
            while (isActive) {
                val state = internalState.value
                if (!state.autoFill.isActive || state.autoFill.isPaused || state.isPaused || state.completionSummary != null) {
                    break
                }
                // Reactive delay: dynamically reads the selected speed every 50ms so switching
                // between 0.5x Slow (3s) and 4x Instant (0.25s) takes effect immediately.
                var elapsedMs = 0L
                while (isActive) {
                    val live = internalState.value
                    if (!live.autoFill.isActive || live.autoFill.isPaused || live.isPaused || live.completionSummary != null) {
                        return@launch
                    }
                    val targetDelay = live.autoFill.speed.delayMs
                    if (elapsedMs >= targetDelay) break
                    val slice = minOf(50L, targetDelay - elapsedMs)
                    delay(slice)
                    elapsedMs += slice
                }
                val latest = internalState.value
                if (!latest.autoFill.isActive || latest.autoFill.isPaused || latest.isPaused || latest.completionSummary != null) {
                    break
                }
                val keepGoing = executeSingleAutoFillStep()
                if (!keepGoing) break
            }
        }
    }

    private suspend fun executeSingleAutoFillStep(): Boolean {
        val state = internalState.value
        val board = state.board ?: return false
        if (state.isPaused || state.completionSummary != null) {
            stopAutoFill()
            return false
        }
        if (board.isSolved) {
            triggerPuzzleSolvedCleanly()
            return false
        }

        val step = withContext(Dispatchers.Default) {
            AutoFillStepFinder.findNextStep(board)
        }
        if (step == null) {
            if (board.isSolved) {
                triggerPuzzleSolvedCleanly()
            } else {
                stopAutoFill()
            }
            return false
        }

        val snapshot = board.snapshot()

        if (step.digit == 0) {
            // Clear a conflicting player entry safely and record on Undo stack
            feedbackController.onPencilOrUndo()
            val cleanedBoard = board.erase(step.target)
            internalState.update {
                it.copy(
                    board = cleanedBoard,
                    undoStack = it.undoStack + snapshot,
                    selectedCell = step.target,
                    activeHint = null,
                    autoFill = it.autoFill.copy(currentStep = step)
                )
            }
            persistSnapshotAsync()
            return true
        }

        // Route placement through the exact same board placement + completion pipeline as human input
        val outcome = commitBoardPlacement(
            board = board,
            position = step.target,
            digit = step.digit,
            autoPruneNotes = true,
            autoFillStep = step
        ) ?: run {
            stopAutoFill()
            return false
        }

        val solved = outcome.puzzleSolved || outcome.board.isSolved
        if (solved) {
            // IMPORTANT: Do NOT cancel `autoFillJob` before finalizing! Launch finalization on
            // `viewModelScope` and return `false` so the loop terminates naturally without
            // throwing CancellationException inside finalizeGame().
            triggerPuzzleSolvedCleanly()
            return false
        }

        persistSnapshotAsync()
        return true
    }

    /**
     * Shared placement & validation core used by both manual digit taps and Auto-Fill steps.
     * Returns null if the placement did not change the board.
     */
    private fun commitBoardPlacement(
        board: SudokuBoard,
        position: CellPosition,
        digit: Int,
        autoPruneNotes: Boolean,
        autoFillStep: AutoFillStep? = null
    ): com.atelier.sudoku.domain.model.PlacementOutcome? {
        val state = internalState.value
        val snapshot = board.snapshot()
        val outcome = board.placeDigit(
            position = position,
            digit = digit,
            autoPruneNotes = autoPruneNotes
        )
        if (!outcome.changed) return null

        val wasEraseToggle = outcome.board.cellAt(position).value == 0
        if (wasEraseToggle) {
            feedbackController.onPencilOrUndo()
            internalState.update {
                it.copy(
                    board = outcome.board,
                    undoStack = it.undoStack + snapshot,
                    activeHint = null
                )
            }
            return outcome
        }

        val isCorrect = outcome.isValidAgainstRules && outcome.matchesSolution
        val nextMistakes = if (isCorrect) state.mistakes else state.mistakes + 1
        val nextStreak = if (isCorrect) state.validStreak + 1 else 0
        val solved = outcome.puzzleSolved || outcome.board.isSolved

        val waveCells = if (isCorrect) outcome.waveCellsFrom(position) else emptyList()
        val waveSignal = if (waveCells.isNotEmpty()) {
            CompletionWaveSignal(
                orderedCells = waveCells,
                isFullPuzzle = solved,
                triggerId = ++signalCounter
            )
        } else null

        when {
            solved -> feedbackController.onPuzzleSolved()
            waveCells.isNotEmpty() -> feedbackController.onUnitComplete()
            isCorrect -> feedbackController.onValidPlacement(streakIndex = state.validStreak)
            else -> feedbackController.onMistake()
        }

        val nextLockedDigit = if (state.inputMode == InputMode.DIGIT_FIRST &&
            state.lockedDigit != null &&
            outcome.board.isDigitComplete(state.lockedDigit)
        ) {
            (1..9).firstOrNull { !outcome.board.isDigitComplete(it) }
        } else {
            state.lockedDigit
        }

        internalState.update {
            it.copy(
                board = outcome.board,
                undoStack = it.undoStack + snapshot,
                selectedCell = if (autoFillStep != null) position else it.selectedCell,
                lockedDigit = nextLockedDigit,
                mistakes = nextMistakes,
                validStreak = nextStreak,
                activeHint = null,
                autoFill = when {
                    solved -> AutoFillUiState(speed = it.autoFill.speed)
                    autoFillStep != null -> it.autoFill.copy(currentStep = autoFillStep)
                    else -> it.autoFill
                },
                popSignal = if (isCorrect) CellAnimationSignal(position, ++signalCounter) else it.popSignal,
                shakeSignal = if (!isCorrect) CellAnimationSignal(position, ++signalCounter) else it.shakeSignal,
                completionWave = waveSignal ?: it.completionWave
            )
        }

        return outcome
    }

    /**
     * Dismisses Auto-Fill cleanly and triggers the Solved / Victory flow on [viewModelScope]
     * so it can never be aborted by Auto-Fill coroutine cancellation.
     */
    private fun triggerPuzzleSolvedCleanly() {
        autoFillJob = null
        internalState.update {
            it.copy(autoFill = AutoFillUiState(speed = it.autoFill.speed))
        }
        viewModelScope.launch {
            finalizeGame(won = true)
        }
    }

    fun setPaused(paused: Boolean) {
        if (internalState.value.completionSummary != null) return
        if (paused && internalState.value.autoFill.isActive) {
            stopAutoFill()
        }
        internalState.update { it.copy(isPaused = paused) }
        if (paused) {
            persistSnapshotAsync()
        }
    }

    fun startNewPuzzle(difficulty: Difficulty = internalState.value.difficulty) {
        stopAutoFill()
        viewModelScope.launch {
            internalState.update { it.copy(isLoading = true, completionSummary = null, isPaused = false) }
            val generated = withContext(Dispatchers.Default) {
                SudokuGenerator.generate(difficulty)
            }
            internalState.update {
                InternalGameState(
                    isLoading = false,
                    difficulty = generated.difficulty,
                    isDailyChallenge = false,
                    dailyDateIso = null,
                    board = generated.board,
                    selectedCell = generated.board.cells.firstOrNull { c -> c.isEmpty }?.position
                )
            }
            persistSnapshotAsync()
        }
    }

    fun continueAfterMistakeLimit() {
        // Allows player to turn off mistake limit or continue with cleared mistake cap
        viewModelScope.launch {
            preferencesRepository.setMistakeLimitEnabled(false)
            internalState.update { it.copy(completionSummary = null) }
        }
    }

    private fun applyDigitToCell(position: CellPosition, digit: Int) {
        val state = internalState.value
        val board = state.board ?: return
        if (board.cellAt(position).isGiven) return

        if (state.isNotesMode && board.cellAt(position).value == 0) {
            feedbackController.onPencilOrUndo()
            val snapshot = board.snapshot()
            val updated = board.toggleNote(position, digit)
            internalState.update {
                it.copy(
                    board = updated,
                    undoStack = it.undoStack + snapshot,
                    activeHint = null
                )
            }
            persistSnapshotAsync()
        } else {
            placeValueInternal(position, digit, forceValueMode = false)
        }
    }

    private fun placeValueInternal(
        position: CellPosition,
        digit: Int,
        forceValueMode: Boolean
    ) {
        viewModelScope.launch {
            val prefs = uiState.value.preferences
            val board = internalState.value.board ?: return@launch

            val outcome = commitBoardPlacement(
                board = board,
                position = position,
                digit = digit,
                autoPruneNotes = prefs.autoPruneNotes || forceValueMode,
                autoFillStep = null
            ) ?: return@launch

            val wasEraseToggle = outcome.board.cellAt(position).value == 0
            if (wasEraseToggle) {
                persistSnapshotAsync()
                return@launch
            }

            val solved = outcome.puzzleSolved || outcome.board.isSolved
            val currentMistakes = internalState.value.mistakes

            if (solved) {
                finalizeGame(won = true)
            } else if (prefs.mistakeLimitEnabled && currentMistakes >= prefs.maxMistakes) {
                finalizeGame(won = false)
            } else {
                persistSnapshotAsync()
            }
        }
    }

    private suspend fun finalizeGame(won: Boolean) {
        val current = internalState.value
        val previousStats = sudokuRepository.statsOverviewFlow.first()
        val prevBest = previousStats.perDifficulty
            .firstOrNull { it.difficulty == current.difficulty }
            ?.bestTimeSeconds

        val isNewBest = if (won) {
            sudokuRepository.recordCompletedGame(
                difficulty = current.difficulty,
                isDailyChallenge = current.isDailyChallenge,
                dailyDateIso = current.dailyDateIso,
                won = true,
                elapsedSeconds = current.elapsedSeconds,
                mistakes = current.mistakes,
                hintsUsed = current.hintsUsed,
                previousBestSeconds = prevBest
            )
        } else {
            // Keep active board in memory so user can choose "Second Chance" or record loss
            false
        }

        internalState.update {
            it.copy(
                completionSummary = GameCompletionSummary(
                    won = won,
                    difficulty = current.difficulty,
                    isDailyChallenge = current.isDailyChallenge,
                    dailyDateIso = current.dailyDateIso,
                    elapsedSeconds = current.elapsedSeconds,
                    mistakes = current.mistakes,
                    hintsUsed = current.hintsUsed,
                    isNewBestTime = isNewBest
                )
            )
        }
    }

    private fun persistSnapshotAsync() {
        val snapshotState = internalState.value
        val board = snapshotState.board ?: return
        if (snapshotState.completionSummary?.won == true) return

        viewModelScope.launch {
            sudokuRepository.saveActiveSession(
                difficulty = snapshotState.difficulty,
                isDailyChallenge = snapshotState.isDailyChallenge,
                dailyDateIso = snapshotState.dailyDateIso,
                board = board,
                undoStack = snapshotState.undoStack,
                elapsedSeconds = snapshotState.elapsedSeconds,
                mistakes = snapshotState.mistakes,
                hintsUsed = snapshotState.hintsUsed
            )
        }
    }

    companion object {
        private const val KEY_SESSION_ACTIVE = "kanso_session_active"
        private const val KEY_SELECTED_INDEX = "kanso_selected_cell_idx"

        fun factory(
            sudokuRepository: SudokuRepository,
            preferencesRepository: UserPreferencesRepository,
            feedbackController: FeedbackController
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val savedStateHandle = extras.createSavedStateHandle()
                return GameViewModel(
                    savedStateHandle = savedStateHandle,
                    sudokuRepository = sudokuRepository,
                    preferencesRepository = preferencesRepository,
                    feedbackController = feedbackController
                ) as T
            }
        }
    }
}
