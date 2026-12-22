package com.atelier.sudoku.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.domain.engine.HintAction
import com.atelier.sudoku.domain.engine.SudokuHint
import com.atelier.sudoku.domain.model.CellPosition
import com.atelier.sudoku.domain.model.SudokuBoard
import com.atelier.sudoku.ui.components.SudokuBoardView
import com.atelier.sudoku.ui.preview.PreviewSampleData
import com.atelier.sudoku.ui.theme.KansoSudokuTheme
import com.atelier.sudoku.ui.util.formatDurationSeconds
import com.atelier.sudoku.ui.viewmodel.GameCompletionSummary
import com.atelier.sudoku.ui.viewmodel.GameUiState
import com.atelier.sudoku.ui.viewmodel.InputMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onCellClick: (CellPosition) -> Unit,
    onDigitClick: (Int) -> Unit,
    onUndo: () -> Unit,
    onErase: () -> Unit,
    onToggleNotes: () -> Unit,
    onHint: () -> Unit,
    onDismissHint: () -> Unit,
    onApplyHint: (SudokuHint) -> Unit,
    onToggleInputMode: () -> Unit,
    onSetPaused: (Boolean) -> Unit,
    onNewPuzzle: () -> Unit,
    onContinueAfterMistakes: () -> Unit,
    settingsSheetContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !state.isLoading && state.completionSummary == null) {
                onSetPaused(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showInlineSettings by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (state.isLoading || state.board == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Top Game Bar
                GameTopBar(
                    title = if (state.isDailyChallenge) {
                        "Daily • ${state.dailyDateIso ?: ""}"
                    } else {
                        state.difficulty.label
                    },
                    mistakes = state.mistakes,
                    mistakeLimitEnabled = state.preferences.mistakeLimitEnabled,
                    maxMistakes = state.preferences.maxMistakes,
                    elapsedSeconds = state.elapsedSeconds,
                    showTimer = state.preferences.showTimer,
                    isPaused = state.isPaused,
                    onBack = onBack,
                    onTogglePause = { onSetPaused(!state.isPaused) },
                    onOpenSettings = { showInlineSettings = true }
                )

                // 2. 1:1 Responsive Sudoku Board
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SudokuBoardView(
                        board = state.board,
                        selectedCell = state.selectedCell,
                        highlightedDigit = state.highlightedDigit,
                        preferences = state.preferences,
                        isPaused = state.isPaused,
                        activeHint = state.activeHint,
                        popSignal = state.popSignal,
                        shakeSignal = state.shakeSignal,
                        completionWave = state.completionWave,
                        onCellClick = onCellClick,
                        onResumeFromPause = { onSetPaused(false) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 3. Controls & Ergonomic Keypad Footer
                Column(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Two-Stage Smart Hint Explanation Banner
                    AnimatedVisibility(
                        visible = state.activeHint != null && !state.isPaused,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        state.activeHint?.let { hint ->
                            SmartHintBanner(
                                hint = hint,
                                onDismiss = onDismissHint,
                                onApply = { onApplyHint(hint) }
                            )
                        }
                    }

                    // Input Mode & Utility Row
                    UtilityActionRow(
                        canUndo = state.canUndo,
                        isNotesMode = state.isNotesMode,
                        inputMode = state.inputMode,
                        hasActiveHint = state.activeHint != null,
                        isPaused = state.isPaused,
                        onUndo = onUndo,
                        onErase = onErase,
                        onToggleNotes = onToggleNotes,
                        onHint = onHint,
                        onToggleInputMode = onToggleInputMode
                    )

                    // Ergonomic 1..9 Number Keypad
                    ErgonomicNumberPad(
                        board = state.board,
                        inputMode = state.inputMode,
                        lockedDigit = state.lockedDigit,
                        isNotesMode = state.isNotesMode,
                        dimCompletedDigits = state.preferences.dimCompletedDigits,
                        enabled = !state.isPaused && state.completionSummary == null,
                        onDigitClick = onDigitClick
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }

        // Quick Settings Modal Sheet inside Active Game
        if (showInlineSettings && settingsSheetContent != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showInlineSettings = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Box(modifier = Modifier.navigationBarsPadding()) {
                    settingsSheetContent()
                }
            }
        }

        // Calm Celebratory Finish / Mistake-Cap Sheet
        state.completionSummary?.let { summary ->
            val finishSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = {
                    if (summary.won) onBack()
                },
                sheetState = finishSheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                CalmFinishSheetContent(
                    summary = summary,
                    onPlayAnother = onNewPuzzle,
                    onReturnHome = onBack,
                    onSecondChance = onContinueAfterMistakes
                )
            }
        }
    }
}

@Composable
private fun GameTopBar(
    title: String,
    mistakes: Int,
    mistakeLimitEnabled: Boolean,
    maxMistakes: Int,
    elapsedSeconds: Long,
    showTimer: Boolean,
    isPaused: Boolean,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Lobby"
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                val mistakesText = if (mistakeLimitEnabled) {
                    "Mistakes $mistakes/$maxMistakes"
                } else {
                    "Mistakes $mistakes"
                }
                Text(
                    text = mistakesText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (mistakeLimitEnabled && mistakes >= maxMistakes - 1 && mistakes > 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (showTimer) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = formatDurationSeconds(elapsedSeconds),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            IconButton(onClick = onTogglePause) {
                Icon(
                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (isPaused) "Resume" else "Pause"
                )
            }

            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Game Settings"
                )
            }
        }
    }
}

@Composable
private fun SmartHintBanner(
    hint: SudokuHint,
    onDismiss: () -> Unit,
    onApply: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = hint.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss hint",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = hint.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(10.dp))

            val actionLabel = when (val act = hint.action) {
                is HintAction.PlaceDigit -> "Place ${act.digit} at ${act.target.label}"
                is HintAction.ClearMistake -> "Clear ${act.target.label}"
                is HintAction.EliminateNotes -> "Prune Candidate ${act.focusDigit}"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(
                    onClick = onApply,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun UtilityActionRow(
    canUndo: Boolean,
    isNotesMode: Boolean,
    inputMode: InputMode,
    hasActiveHint: Boolean,
    isPaused: Boolean,
    onUndo: () -> Unit,
    onErase: () -> Unit,
    onToggleNotes: () -> Unit,
    onHint: () -> Unit,
    onToggleInputMode: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        UtilityButton(
            icon = Icons.AutoMirrored.Rounded.Undo,
            label = "Undo",
            enabled = canUndo,
            active = false,
            onClick = onUndo
        )
        UtilityButton(
            icon = Icons.AutoMirrored.Rounded.Backspace,
            label = "Erase",
            enabled = !isPaused,
            active = false,
            onClick = onErase
        )
        UtilityButton(
            icon = Icons.Rounded.Edit,
            label = if (isNotesMode) "Notes ON" else "Notes",
            enabled = !isPaused,
            active = isNotesMode,
            onClick = onToggleNotes
        )
        UtilityButton(
            icon = Icons.Rounded.Lightbulb,
            label = if (hasActiveHint) "Apply" else "Hint",
            enabled = !isPaused,
            active = hasActiveHint,
            onClick = onHint
        )
        UtilityButton(
            icon = if (inputMode == InputMode.DIGIT_FIRST) Icons.Rounded.Lock else Icons.Rounded.TouchApp,
            label = if (inputMode == InputMode.DIGIT_FIRST) "Digit Lock" else "Cell First",
            enabled = !isPaused,
            active = inputMode == InputMode.DIGIT_FIRST,
            onClick = onToggleInputMode
        )
    }
}

@Composable
private fun UtilityButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.38f)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (active) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErgonomicNumberPad(
    board: SudokuBoard,
    inputMode: InputMode,
    lockedDigit: Int?,
    isNotesMode: Boolean,
    dimCompletedDigits: Boolean,
    enabled: Boolean,
    onDigitClick: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        for (digit in 1..9) {
            val remaining = board.remainingCountForDigit(digit)
            val isCompleted = remaining == 0
            val isLocked = inputMode == InputMode.DIGIT_FIRST && lockedDigit == digit
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val pressScale by animateFloatAsState(
                targetValue = if (isPressed) 0.92f else 1f,
                label = "key_scale"
            )

            val shouldDim = dimCompletedDigits && isCompleted && !isLocked

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = when {
                    isLocked -> MaterialTheme.colorScheme.primary
                    isNotesMode -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .alpha(if (shouldDim) 0.30f else if (!enabled) 0.45f else 1f)
                    .let { m ->
                        if (isNotesMode && !isLocked) {
                            m.border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(14.dp)
                            )
                        } else m
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onDigitClick(digit) }
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = digit.toString(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLocked) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Text(
                        text = if (isCompleted) "✓" else remaining.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLocked) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalmFinishSheetContent(
    summary: GameCompletionSummary,
    onPlayAnother: () -> Unit,
    onReturnHome: () -> Unit,
    onSecondChance: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (summary.won) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (summary.isDailyChallenge) "Daily Challenge Complete" else "Puzzle Solved",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (summary.isNewBestTime) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = "New Personal Best • ${summary.difficulty.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FinishMetric("Time", formatDurationSeconds(summary.elapsedSeconds))
                    FinishMetric("Difficulty", summary.difficulty.label)
                    FinishMetric("Mistakes", summary.mistakes.toString())
                    FinishMetric("Hints", summary.hintsUsed.toString())
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onPlayAnother,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Another ${summary.difficulty.label} Puzzle")
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onReturnHome,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Return to Lobby")
            }
        } else {
            Text(
                text = "Mistake Limit Reached",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "You reached 3 mistakes on this ${summary.difficulty.label} board. Would you like to continue without a mistake limit or begin a fresh puzzle?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onSecondChance,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue Without Limit")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onPlayAnother,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Try Fresh Puzzle")
            }
            TextButton(onClick = onReturnHome) {
                Text("Return to Lobby")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun FinishMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, name = "Game Screen - Active Notes")
@Composable
private fun GameScreenPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.WARM_PAPER) {
        GameScreen(
            state = PreviewSampleData.sampleGameState,
            onBack = {},
            onCellClick = {},
            onDigitClick = {},
            onUndo = {},
            onErase = {},
            onToggleNotes = {},
            onHint = {},
            onDismissHint = {},
            onApplyHint = {},
            onToggleInputMode = {},
            onSetPaused = {},
            onNewPuzzle = {},
            onContinueAfterMistakes = {}
        )
    }
}

@Preview(showBackground = true, name = "Game Screen - Smart Hint Coach Slate Ink")
@Composable
private fun GameScreenSmartHintPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.SLATE_INK) {
        GameScreen(
            state = PreviewSampleData.sampleGameState.copy(
                activeHint = PreviewSampleData.sampleHint,
                selectedCell = PreviewSampleData.sampleHint.primaryCell
            ),
            onBack = {},
            onCellClick = {},
            onDigitClick = {},
            onUndo = {},
            onErase = {},
            onToggleNotes = {},
            onHint = {},
            onDismissHint = {},
            onApplyHint = {},
            onToggleInputMode = {},
            onSetPaused = {},
            onNewPuzzle = {},
            onContinueAfterMistakes = {}
        )
    }
}
