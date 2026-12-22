package com.atelier.sudoku.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.atelier.sudoku.ui.theme.GlassBottomSheetOverlay
import com.atelier.sudoku.ui.theme.GlassCard
import com.atelier.sudoku.ui.theme.GlassDialogOverlay
import com.atelier.sudoku.ui.theme.GlassIconButton
import com.atelier.sudoku.ui.theme.GlassMotion
import com.atelier.sudoku.ui.theme.GlassPrimaryButton
import com.atelier.sudoku.ui.theme.GlassSecondaryButton
import com.atelier.sudoku.ui.theme.KansoFontFamily
import com.atelier.sudoku.ui.theme.KansoSudokuTheme
import com.atelier.sudoku.ui.theme.LiquidGlassBackdrop
import com.atelier.sudoku.ui.theme.LocalGlassPalette
import com.atelier.sudoku.ui.theme.liquidGlassSurface
import com.atelier.sudoku.ui.util.formatDurationSeconds
import com.atelier.sudoku.ui.viewmodel.AutoFillSpeed
import com.atelier.sudoku.ui.viewmodel.AutoFillUiState
import com.atelier.sudoku.ui.viewmodel.GameCompletionSummary
import com.atelier.sudoku.ui.viewmodel.GameUiState
import com.atelier.sudoku.ui.viewmodel.InputMode
import java.util.Locale

private val KeypadNumeralStyle = TextStyle(
    fontFamily = KansoFontFamily,
    fontFeatureSettings = "tnum",
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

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
    onToggleAutoFill: () -> Unit = {},
    onToggleAutoFillPause: () -> Unit = {},
    onAutoFillNextStep: () -> Unit = {},
    onSelectAutoFillSpeed: (AutoFillSpeed) -> Unit = {},
    onStopAutoFill: () -> Unit = {},
    onSetPaused: (Boolean) -> Unit,
    onNewPuzzle: () -> Unit,
    onContinueAfterMistakes: () -> Unit,
    settingsSheetContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentState by rememberUpdatedState(state)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !currentState.isLoading && currentState.completionSummary == null) {
                onStopAutoFill()
                onSetPaused(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showInlineSettings by remember { mutableStateOf(false) }

    // Reliable system back gesture: dismiss active overlays/hints or cleanly return to Home
    BackHandler(enabled = true) {
        when {
            showInlineSettings -> showInlineSettings = false
            state.activeHint != null -> onDismissHint()
            else -> {
                onStopAutoFill()
                onBack()
            }
        }
    }

    val isGameOver = state.completionSummary != null
    val isPauseOverlayVisible = state.isPaused && !isGameOver && !showInlineSettings
    val isOverlayActive = isGameOver || state.isPaused || showInlineSettings

    // Root Box strictly separates the blurred background game container from crisp sibling overlays
    LiquidGlassBackdrop(
        modifier = modifier,
        overlayBlurActive = isOverlayActive,
        overlayBlurRadius = 22.dp,
        overlay = {
            // Sibling 1: Paused Glass Dialog
            GlassDialogOverlay(
                visible = isPauseOverlayVisible,
                onDismissRequest = { onSetPaused(false) }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Paused",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The board is hidden while paused",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    GlassPrimaryButton(
                        text = "Resume",
                        onClick = { onSetPaused(false) },
                        height = 50.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Back to home",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Sibling 2: Game Over (3/3 mistakes) & Victory Glass Dialog
            GlassDialogOverlay(
                visible = isGameOver,
                onDismissRequest = if (state.completionSummary?.won == true) onBack else null
            ) {
                state.completionSummary?.let { summary ->
                    CalmFinishGlassDialogContent(
                        summary = summary,
                        onPlayAnother = onNewPuzzle,
                        onReturnHome = onBack,
                        onSecondChance = onContinueAfterMistakes
                    )
                }
            }

            // Sibling 3: Inline Settings Glass Bottom Sheet
            GlassBottomSheetOverlay(
                visible = showInlineSettings && settingsSheetContent != null,
                onDismissRequest = { showInlineSettings = false }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    GlassIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close settings",
                        onClick = { showInlineSettings = false },
                        size = 34.dp,
                        iconSize = 17.dp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                ) {
                    settingsSheetContent?.invoke()
                }
            }
        }
    ) {
        if (state.isLoading || state.board == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    cornerRadius = 24.dp,
                    elevated = true,
                    contentPadding = PaddingValues(24.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Floating Liquid Glass Top Bar
                GameFloatingTopBar(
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
                    onOpenSettings = { showInlineSettings = true },
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                )

                // 2. Hero 1:1 Liquid Glass Sudoku Board (zero per-cell RenderEffects)
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = 500.dp)
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SudokuBoardView(
                        board = state.board,
                        selectedCell = state.selectedCell,
                        highlightedDigit = state.highlightedDigit,
                        preferences = state.preferences,
                        isPaused = state.isPaused,
                        activeHint = state.activeHint,
                        autoFillStep = state.autoFill.currentStep.takeIf { state.autoFill.isActive },
                        popSignal = state.popSignal,
                        shakeSignal = state.shakeSignal,
                        completionWave = state.completionWave,
                        onCellClick = onCellClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 3. Floating Bottom Instrument Deck (Auto-Fill Pill / Smart Hint + Toolbar + 5x2 Keypad)
                Column(
                    modifier = Modifier
                        .widthIn(max = 500.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Interactive Step-by-Step Auto-Fill Explanation Pill
                    AnimatedVisibility(
                        visible = state.autoFill.isActive && !state.isPaused,
                        enter = fadeIn() + expandVertically(animationSpec = GlassMotion.sheetSpring()),
                        exit = fadeOut() + shrinkVertically(animationSpec = GlassMotion.sheetSpring())
                    ) {
                        AutoFillExplanationGlassPill(
                            autoFill = state.autoFill,
                            onTogglePause = onToggleAutoFillPause,
                            onNextStep = onAutoFillNextStep,
                            onSelectSpeed = onSelectAutoFillSpeed,
                            onStop = onStopAutoFill
                        )
                    }

                    // Smart Hint Banner (when not in auto-fill)
                    AnimatedVisibility(
                        visible = state.activeHint != null && !state.autoFill.isActive && !state.isPaused,
                        enter = fadeIn() + expandVertically(animationSpec = GlassMotion.sheetSpring()),
                        exit = fadeOut() + shrinkVertically(animationSpec = GlassMotion.sheetSpring())
                    ) {
                        state.activeHint?.let { hint ->
                            SmartHintGlassBanner(
                                hint = hint,
                                onDismiss = onDismissHint,
                                onApply = { onApplyHint(hint) }
                            )
                        }
                    }

                    FloatingGlassToolDock(
                        canUndo = state.canUndo,
                        undoDepth = state.undoDepth,
                        isNotesMode = state.isNotesMode,
                        inputMode = state.inputMode,
                        hasActiveHint = state.activeHint != null,
                        isAutoFillActive = state.autoFill.isActive,
                        isPaused = state.isPaused,
                        onUndo = onUndo,
                        onToggleNotes = onToggleNotes,
                        onToggleInputMode = onToggleInputMode,
                        onHint = onHint,
                        onToggleAutoFill = onToggleAutoFill
                    )

                    LiquidGlassKeypad(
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
}

@Composable
private fun AutoFillExplanationGlassPill(
    autoFill: AutoFillUiState,
    onTogglePause: () -> Unit,
    onNextStep: () -> Unit,
    onSelectSpeed: (AutoFillSpeed) -> Unit,
    onStop: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val step = autoFill.currentStep

    GlassCard(
        cornerRadius = 22.dp,
        elevated = true,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Row 1: Technique badge + Target + Playback buttons (Pause/Resume, Next, Stop)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = step?.technique?.label ?: "Auto-fill",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                    if (step != null && step.digit in 1..9) {
                        Text(
                            text = "${step.target.label} → ${step.digit}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniPlaybackButton(
                        icon = if (autoFill.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (autoFill.isPaused) "Resume auto-fill" else "Pause auto-fill",
                        emphasized = autoFill.isPaused,
                        onClick = onTogglePause
                    )

                    MiniPlaybackButton(
                        icon = Icons.Rounded.SkipNext,
                        contentDescription = "Next step",
                        emphasized = false,
                        onClick = onNextStep
                    )

                    MiniPlaybackButton(
                        icon = Icons.Rounded.Stop,
                        contentDescription = "Stop auto-fill",
                        emphasized = false,
                        tint = MaterialTheme.colorScheme.error,
                        onClick = onStop
                    )
                }
            }

            // Row 2: Plain-English explanation text
            AnimatedContent(
                targetState = step?.explanation ?: "Finding the next logical move…",
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                label = "autofill_explanation_text"
            ) { explanation ->
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Row 3: Explicit 4-Speed Selector Pill (Slow 0.5x | Normal 1x | Fast 2x | Instant 4x)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(glass.controlTrack)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                AutoFillSpeed.entries.forEach { speed ->
                    val selected = autoFill.speed == speed
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = GlassMotion.colorSpring(),
                        label = "speed_pill_bg_${speed.name}"
                    )
                    val pillFg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = GlassMotion.colorSpring(),
                        label = "speed_pill_fg_${speed.name}"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .clip(CircleShape)
                            .background(pillBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectSpeed(speed) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${speed.displayName} ${speed.shortLabel}",
                            fontSize = 10.sp,
                            fontFamily = KansoFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = pillFg,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPlaybackButton(
    icon: ImageVector,
    contentDescription: String,
    emphasized: Boolean,
    onClick: () -> Unit,
    tint: Color = if (emphasized) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
) {
    val glass = LocalGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "playback_btn_scale"
    )

    Box(
        modifier = Modifier
            .size(30.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(
                when {
                    emphasized -> MaterialTheme.colorScheme.primary
                    glass.isDark -> Color.White.copy(alpha = 0.11f)
                    else -> Color.Black.copy(alpha = 0.07f)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun GameFloatingTopBar(
    title: String,
    mistakes: Int,
    mistakeLimitEnabled: Boolean,
    maxMistakes: Int,
    elapsedSeconds: Long,
    showTimer: Boolean,
    isPaused: Boolean,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val isDanger = mistakeLimitEnabled && mistakes >= maxMistakes - 1 && mistakes > 0
    val errLabel = when {
        mistakeLimitEnabled -> "$mistakes/$maxMistakes err"
        mistakes > 0 -> "$mistakes err"
        else -> "Clean"
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlassIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
            size = 42.dp,
            iconSize = 20.dp
        )

        // Center Floating Glass Status Capsule
        Row(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .liquidGlassSurface(
                    glass = glass,
                    shape = CircleShape,
                    elevated = true,
                    rimWidth = 1.dp
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = errLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDanger) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isDanger) MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }

            if (showTimer) {
                Text(
                    text = formatDurationSeconds(elapsedSeconds),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Right Floating Pause + Settings Capsule
        Row(
            modifier = Modifier
                .height(42.dp)
                .liquidGlassSurface(
                    glass = glass,
                    shape = CircleShape,
                    elevated = true,
                    rimWidth = 1.dp
                )
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SmallCapsuleIcon(
                icon = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = if (isPaused) "Resume" else "Pause",
                onClick = onTogglePause
            )
            SmallCapsuleIcon(
                icon = Icons.Rounded.Tune,
                contentDescription = "Settings",
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun SmallCapsuleIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "capsule_icon_scale"
    )
    Box(
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun SmartHintGlassBanner(
    hint: SudokuHint,
    onDismiss: () -> Unit,
    onApply: () -> Unit
) {
    val glass = LocalGlassPalette.current
    GlassCard(
        cornerRadius = 22.dp,
        elevated = true,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hint.technique.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (glass.isDark) Color.White.copy(alpha = 0.10f)
                            else Color.Black.copy(alpha = 0.06f)
                        )
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss hint",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = hint.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            val actionLabel = when (val act = hint.action) {
                is HintAction.PlaceDigit -> "Place ${act.digit} at ${act.target.label}"
                is HintAction.ClearMistake -> "Clear ${act.target.label}"
                is HintAction.EliminateNotes -> "Remove candidate ${act.focusDigit}"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                GlassPrimaryButton(
                    text = actionLabel,
                    onClick = onApply,
                    height = 36.dp
                )
            }
        }
    }
}

@Composable
private fun FloatingGlassToolDock(
    canUndo: Boolean,
    undoDepth: Int,
    isNotesMode: Boolean,
    inputMode: InputMode,
    hasActiveHint: Boolean,
    isAutoFillActive: Boolean,
    isPaused: Boolean,
    onUndo: () -> Unit,
    onToggleNotes: () -> Unit,
    onToggleInputMode: () -> Unit,
    onHint: () -> Unit,
    onToggleAutoFill: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val dockShape = RoundedCornerShape(22.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                glass = glass,
                shape = dockShape,
                elevated = false,
                rimWidth = 1.dp
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassToolButton(
            icon = Icons.AutoMirrored.Rounded.Undo,
            label = if (undoDepth > 0) "Undo ($undoDepth)" else "Undo",
            enabled = canUndo,
            active = false,
            onClick = onUndo,
            modifier = Modifier.weight(1f)
        )
        GlassToolButton(
            icon = Icons.Rounded.Edit,
            label = if (isNotesMode) "Notes on" else "Notes",
            enabled = !isPaused,
            active = isNotesMode,
            onClick = onToggleNotes,
            modifier = Modifier.weight(1f)
        )
        GlassToolButton(
            icon = Icons.Rounded.Lock,
            label = if (inputMode == InputMode.DIGIT_FIRST) "Lock on" else "Lock",
            enabled = !isPaused,
            active = inputMode == InputMode.DIGIT_FIRST,
            onClick = onToggleInputMode,
            modifier = Modifier.weight(1f)
        )
        GlassToolButton(
            icon = Icons.Rounded.Lightbulb,
            label = if (hasActiveHint) "Apply" else "Hint",
            enabled = !isPaused,
            active = hasActiveHint,
            onClick = onHint,
            modifier = Modifier.weight(1f)
        )
        GlassToolButton(
            icon = Icons.Rounded.AutoAwesome,
            label = "Auto-fill",
            enabled = !isPaused,
            active = isAutoFillActive,
            onClick = onToggleAutoFill,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun GlassToolButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "tool_press_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = GlassMotion.colorSpring(),
        label = "tool_bg_color"
    )
    val fgColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        animationSpec = GlassMotion.colorSpring(),
        label = "tool_fg_color"
    )

    val pillShape = RoundedCornerShape(17.dp)

    Column(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (enabled) 1f else 0.34f)
            .clip(pillShape)
            .background(bgColor, pillShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fgColor,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontFamily = KansoFontFamily,
            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Clean, airy 5x2 Liquid Glass keypad:
 * Uniform low-opacity translucent glass fill, razor-sharp 1dp top-lit specular rim,
 * zero heavy dark bottom gradients, high-contrast 26sp numerals, and spring compression.
 */
@Composable
private fun LiquidGlassKeypad(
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
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (digit in 1..5) {
                LiquidDigitKey(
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (digit in 6..9) {
                LiquidDigitKey(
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

            LiquidEraseKey(
                enabled = enabled,
                onClick = onEraseClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LiquidDigitKey(
    digit: Int,
    remaining: Int,
    isLocked: Boolean,
    isNotesMode: Boolean,
    dimCompletedDigits: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val isCompleted = remaining == 0
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "digit_key_scale"
    )

    val shouldDim = dimCompletedDigits && isCompleted && !isLocked
    val shape = RoundedCornerShape(18.dp)

    val contentColor = when {
        isLocked -> MaterialTheme.colorScheme.onPrimary
        isNotesMode -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }

    val keyModifier = if (isLocked) {
        Modifier
            .clip(shape)
            .background(color = MaterialTheme.colorScheme.primary, shape = shape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.65f),
                    0.45f to Color.White.copy(alpha = 0.16f),
                    1.0f to Color.White.copy(alpha = 0.05f)
                ),
                shape = shape
            )
    } else {
        Modifier.liquidGlassSurface(
            glass = glass,
            shape = shape,
            elevated = true,
            tint = if (isNotesMode) MaterialTheme.colorScheme.primary else null,
            rimWidth = 1.dp
        )
    }

    Box(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (shouldDim) 0.24f else if (!enabled) 0.40f else 1f)
            .then(keyModifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Text(
            text = digit.toString(),
            fontSize = 26.sp,
            fontWeight = if (isNotesMode && !isLocked) FontWeight.Medium else FontWeight.Bold,
            color = contentColor,
            style = KeypadNumeralStyle,
            modifier = Modifier.align(Alignment.Center)
        )

        if (!isCompleted) {
            Text(
                text = remaining.toString(),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isLocked) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = KeypadNumeralStyle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 7.dp)
            )
        }
    }
}

@Composable
private fun LiquidEraseKey(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "erase_key_scale"
    )
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (enabled) 1f else 0.40f)
            .liquidGlassSurface(
                glass = glass,
                shape = shape,
                elevated = true,
                rimWidth = 1.dp
            )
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
private fun CalmFinishGlassDialogContent(
    summary: GameCompletionSummary,
    onPlayAnother: () -> Unit,
    onReturnHome: () -> Unit,
    onSecondChance: () -> Unit
) {
    val glass = LocalGlassPalette.current

    Column(modifier = Modifier.fillMaxWidth()) {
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Solved",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (summary.isNewBestTime) {
                    Text(
                        text = "Personal best",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            GlassCard(
                cornerRadius = 20.dp,
                elevated = false
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    FinishGlassCell("Time", formatDurationSeconds(summary.elapsedSeconds), Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .width(0.75.dp)
                            .fillMaxHeight()
                            .background(glass.divider)
                    )
                    FinishGlassCell("Mistakes", summary.mistakes.toString(), Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .width(0.75.dp)
                            .fillMaxHeight()
                            .background(glass.divider)
                    )
                    FinishGlassCell("Hints", summary.hintsUsed.toString(), Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            GlassPrimaryButton(
                text = "New ${summary.difficulty.label.lowercase(Locale.US)} game",
                onClick = onPlayAnother,
                height = 52.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = onReturnHome,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Back to home",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Text(
                text = "Game over",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Three mistakes reached",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Keep playing without a limit, or start a new game.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(22.dp))
            GlassPrimaryButton(
                text = "Keep playing",
                onClick = onSecondChance,
                height = 52.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            GlassSecondaryButton(
                text = "New game",
                onClick = onPlayAnother,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = onReturnHome,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Back to home",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FinishGlassCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, name = "Game Screen - Liquid Glass Light")
@Composable
private fun GameScreenPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.SLATE_INK) {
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

@Preview(showBackground = true, name = "Game Screen - Liquid Glass Smart Hint Dark")
@Composable
private fun GameScreenSmartHintPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.OLED_NIGHT) {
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
