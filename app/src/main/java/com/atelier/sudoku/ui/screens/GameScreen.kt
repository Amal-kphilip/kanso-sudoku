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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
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
import java.util.Locale

private val KeypadNumeralStyle = TextStyle(
    fontFeatureSettings = "tnum",
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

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
    val currentState by androidx.compose.runtime.rememberUpdatedState(state)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !currentState.isLoading && currentState.completionSummary == null) {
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
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onBackground,
                    strokeWidth = 2.5.dp
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Crisp Architectural Header Bar
                GameTopBar(
                    title = if (state.isDailyChallenge) {
                        "Daily · ${state.dailyDateIso ?: ""}"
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

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // 2. Main Play Area: Near-Full-Bleed 9x9 Board + Large 5x2 Keypad
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Near-edge-to-edge 1:1 Sudoku Grid
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .widthIn(max = 500.dp)
                            .fillMaxWidth(),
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

                    // Bottom Instrument Deck (Smart Hint Banner + Segmented Tools + 5x2 Large Keypad)
                    Column(
                        modifier = Modifier
                            .widthIn(max = 500.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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

                        SegmentedToolStrip(
                            canUndo = state.canUndo,
                            undoDepth = state.undoDepth,
                            isNotesMode = state.isNotesMode,
                            inputMode = state.inputMode,
                            hasActiveHint = state.activeHint != null,
                            isPaused = state.isPaused,
                            onUndo = onUndo,
                            onToggleNotes = onToggleNotes,
                            onToggleInputMode = onToggleInputMode,
                            onHint = onHint
                        )

                        LargeTwoRowKeypad(
                            board = state.board,
                            inputMode = state.inputMode,
                            lockedDigit = state.lockedDigit,
                            isNotesMode = state.isNotesMode,
                            dimCompletedDigits = state.preferences.dimCompletedDigits,
                            enabled = !state.isPaused && state.completionSummary == null,
                            onDigitClick = onDigitClick,
                            onEraseClick = onErase
                        )
                    }
                }
            }
        }

        if (showInlineSettings && settingsSheetContent != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showInlineSettings = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            ) {
                Box(modifier = Modifier.navigationBarsPadding()) {
                    settingsSheetContent()
                }
            }
        }

        state.completionSummary?.let { summary ->
            val finishSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = {
                    if (summary.won) onBack()
                },
                sheetState = finishSheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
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
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.width(10.dp))
            val errLabel = if (mistakeLimitEnabled) {
                "Mistakes $mistakes/$maxMistakes"
            } else if (mistakes > 0) {
                "Mistakes $mistakes"
            } else {
                "No mistakes"
            }
            val isDanger = mistakeLimitEnabled && mistakes >= maxMistakes - 1 && mistakes > 0
            Text(
                text = errLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (isDanger) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showTimer) {
                Text(
                    text = formatDurationSeconds(elapsedSeconds),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
            IconButton(onClick = onTogglePause) {
                Icon(
                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (isPaused) "Resume" else "Pause",
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Settings",
                    modifier = Modifier.size(20.dp)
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
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = hint.technique.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss hint",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onDismiss)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = hint.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        val actionLabel = when (val act = hint.action) {
            is HintAction.PlaceDigit -> "Place ${act.digit} at ${act.target.label}"
            is HintAction.ClearMistake -> "Clear ${act.target.label}"
            is HintAction.EliminateNotes -> "Remove candidate ${act.focusDigit}"
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onApply,
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun SegmentedToolStrip(
    canUndo: Boolean,
    undoDepth: Int,
    isNotesMode: Boolean,
    inputMode: InputMode,
    hasActiveHint: Boolean,
    isPaused: Boolean,
    onUndo: () -> Unit,
    onToggleNotes: () -> Unit,
    onToggleInputMode: () -> Unit,
    onHint: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
    ) {
        ToolSegment(
            icon = Icons.AutoMirrored.Rounded.Undo,
            label = if (undoDepth > 0) "Undo ($undoDepth)" else "Undo",
            enabled = canUndo,
            active = false,
            onClick = onUndo,
            modifier = Modifier.weight(1f)
        )
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ToolSegment(
            icon = Icons.Rounded.Edit,
            label = if (isNotesMode) "Notes on" else "Notes",
            enabled = !isPaused,
            active = isNotesMode,
            onClick = onToggleNotes,
            modifier = Modifier.weight(1.1f)
        )
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ToolSegment(
            icon = Icons.Rounded.Lock,
            label = if (inputMode == InputMode.DIGIT_FIRST) "Digit first: on" else "Digit first",
            enabled = !isPaused,
            active = inputMode == InputMode.DIGIT_FIRST,
            onClick = onToggleInputMode,
            modifier = Modifier.weight(1f)
        )
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ToolSegment(
            icon = Icons.Rounded.Lightbulb,
            label = if (hasActiveHint) "Apply" else "Hint",
            enabled = !isPaused,
            active = hasActiveHint,
            onClick = onHint,
            modifier = Modifier.weight(0.95f)
        )
    }
}

@Composable
private fun ToolSegment(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface
    val fg = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .height(42.dp)
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.35f)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1
        )
    }
}

/**
 * Ergonomic 5x2 large-target keypad:
 * Row 1: 1  2  3  4  5
 * Row 2: 6  7  8  9  ⌫ (Erase)
 * Every key exceeds 68dp x 54dp on standard phones with bold 27sp optical digits.
 */
@Composable
private fun LargeTwoRowKeypad(
    board: SudokuBoard,
    inputMode: InputMode,
    lockedDigit: Int?,
    isNotesMode: Boolean,
    dimCompletedDigits: Boolean,
    enabled: Boolean,
    onDigitClick: (Int) -> Unit,
    onEraseClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Row 1: Digits 1..5
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (digit in 1..5) {
                LargeDigitKey(
                    digit = digit,
                    remaining = board.remainingCountForDigit(digit),
                    isLocked = inputMode == InputMode.DIGIT_FIRST && lockedDigit == digit,
                    isNotesMode = isNotesMode,
                    dimCompletedDigits = dimCompletedDigits,
                    enabled = enabled,
                    onClick = { onDigitClick(digit) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row 2: Digits 6..9 + Erase key
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (digit in 6..9) {
                LargeDigitKey(
                    digit = digit,
                    remaining = board.remainingCountForDigit(digit),
                    isLocked = inputMode == InputMode.DIGIT_FIRST && lockedDigit == digit,
                    isNotesMode = isNotesMode,
                    dimCompletedDigits = dimCompletedDigits,
                    enabled = enabled,
                    onClick = { onDigitClick(digit) },
                    modifier = Modifier.weight(1f)
                )
            }

            EraseKey(
                enabled = enabled,
                onClick = onEraseClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LargeDigitKey(
    digit: Int,
    remaining: Int,
    isLocked: Boolean,
    isNotesMode: Boolean,
    dimCompletedDigits: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = remaining == 0
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        label = "digit_key_scale"
    )

    val shouldDim = dimCompletedDigits && isCompleted && !isLocked
    val shape = RoundedCornerShape(6.dp)

    val containerColor = when {
        isLocked -> MaterialTheme.colorScheme.primary
        isNotesMode -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isLocked -> MaterialTheme.colorScheme.primary
        isNotesMode -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val contentColor = if (isLocked) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (shouldDim) 0.26f else if (!enabled) 0.4f else 1f)
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Big optical center digit
        Text(
            text = digit.toString(),
            fontSize = 26.sp,
            fontWeight = if (isNotesMode && !isLocked) FontWeight.Medium else FontWeight.Bold,
            color = contentColor,
            style = KeypadNumeralStyle,
            modifier = Modifier.align(Alignment.Center)
        )

        // Subtle remaining count in top-right corner
        if (!isCompleted) {
            Text(
                text = remaining.toString(),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isLocked) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = KeypadNumeralStyle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 6.dp)
            )
        }
    }
}

@Composable
private fun EraseKey(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        label = "erase_key_scale"
    )
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Backspace,
            contentDescription = "Erase cell",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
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
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        if (summary.won) {
            Text(
                text = if (summary.isDailyChallenge) "Daily puzzle" else summary.difficulty.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Solved",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (summary.isNewBestTime) {
                    Text(
                        text = "Personal best",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
            ) {
                FinishLedgerCell("Time", formatDurationSeconds(summary.elapsedSeconds), Modifier.weight(1f))
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FinishLedgerCell("Mistakes", summary.mistakes.toString(), Modifier.weight(1f))
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FinishLedgerCell("Hints", summary.hintsUsed.toString(), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onPlayAnother,
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "New ${summary.difficulty.label.lowercase(Locale.US)} game",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = onReturnHome,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Back to home",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        } else {
            Text(
                text = "Three mistakes",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Keep playing without a limit, or start a new game.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onSecondChance,
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Keep playing", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onPlayAnother,
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("New game", style = MaterialTheme.typography.labelLarge)
            }
            TextButton(
                onClick = onReturnHome,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Home", style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun FinishLedgerCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, name = "Game Screen - Swiss Print Light")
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

@Preview(showBackground = true, name = "Game Screen - Smart Hint Slate Ink")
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
