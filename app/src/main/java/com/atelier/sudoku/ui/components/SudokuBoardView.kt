package com.atelier.sudoku.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atelier.sudoku.data.preferences.UserPreferences
import com.atelier.sudoku.domain.engine.SudokuHint
import com.atelier.sudoku.domain.model.Cell
import com.atelier.sudoku.domain.model.CellPosition
import com.atelier.sudoku.domain.model.SudokuBoard
import com.atelier.sudoku.ui.theme.LocalSudokuBoardColors
import com.atelier.sudoku.ui.viewmodel.CellAnimationSignal
import com.atelier.sudoku.ui.viewmodel.CompletionWaveSignal
import kotlin.math.PI
import kotlin.math.sin

/**
 * 60/120fps responsive 1:1 Sudoku canvas with zero layout shift when toggling pencil marks,
 * smooth animated selection/peer/matching highlights, spring placement pops, gentle mistake shake,
 * staggered completion waves, and a privacy blur veil when paused.
 */
@Composable
fun SudokuBoardView(
    board: SudokuBoard,
    selectedCell: CellPosition?,
    highlightedDigit: Int?,
    preferences: UserPreferences,
    isPaused: Boolean,
    activeHint: SudokuHint?,
    popSignal: CellAnimationSignal?,
    shakeSignal: CellAnimationSignal?,
    completionWave: CompletionWaveSignal?,
    onCellClick: (CellPosition) -> Unit,
    onResumeFromPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardColors = LocalSudokuBoardColors.current
    val shape = RoundedCornerShape(14.dp)

    // Subtle breathing alpha for conflicts (never harsh strobing)
    val infiniteTransition = rememberInfiniteTransition(label = "conflict_pulse")
    val conflictPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.58f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "conflict_alpha"
    )

    // Staggered completion wave progress (0f -> 1f)
    val waveProgress = remember { Animatable(0f) }
    val waveOrderMap = remember(completionWave?.triggerId) {
        completionWave?.orderedCells
            ?.withIndex()
            ?.associate { (idx, pos) -> pos to idx }
            ?: emptyMap()
    }

    LaunchedEffect(completionWave?.triggerId) {
        if (completionWave != null && completionWave.orderedCells.isNotEmpty()) {
            waveProgress.snapTo(0f)
            val durationMs = if (completionWave.isFullPuzzle) 1050 else 580
            waveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
            )
            waveProgress.snapTo(0f)
        }
    }

    val blurModifier = if (isPaused && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(18.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(boardColors.boardSurface),
        contentAlignment = Alignment.Center
    ) {
        // 1. Interactive 9x9 cell matrix (masked or blurred when paused)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0..8) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (col in 0..8) {
                            val pos = CellPosition(row, col)
                            val cell = board.cellAt(pos)

                            val isSelected = preferences.highlightSelected && selectedCell == pos
                            val isPeer = preferences.highlightPeerZones &&
                                selectedCell != null &&
                                selectedCell != pos &&
                                pos.sharesPeerUnitWith(selectedCell)
                            val isMatchingDigit = preferences.highlightMatchingDigits &&
                                highlightedDigit != null &&
                                cell.value == highlightedDigit &&
                                !isSelected
                            val isConflict = preferences.highlightConflicts && cell.isConflict
                            val isHintTarget = activeHint?.primaryCell == pos
                            val isHintEvidence = activeHint?.evidenceCells?.contains(pos) == true

                            val waveRank = waveOrderMap[pos]
                            val totalWaveCount = waveOrderMap.size.coerceAtLeast(1)
                            val waveAlpha = if (waveRank != null && waveProgress.value > 0f && waveProgress.value < 1f) {
                                val staggerSpan = 0.62f
                                val cellStart = (waveRank.toFloat() / totalWaveCount.toFloat()) * staggerSpan
                                val localT = ((waveProgress.value - cellStart) / (1f - staggerSpan)).coerceIn(0f, 1f)
                                sin(localT * PI).toFloat()
                            } else 0f

                            SudokuCellItem(
                                cell = if (isPaused) cell.copy(value = 0, notesMask = 0, isConflict = false) else cell,
                                highlightedDigit = if (isPaused) null else highlightedDigit,
                                isSelected = !isPaused && isSelected,
                                isPeer = !isPaused && isPeer,
                                isMatchingDigit = !isPaused && isMatchingDigit,
                                isConflict = !isPaused && isConflict,
                                conflictPulseAlpha = conflictPulseAlpha,
                                isHintTarget = !isPaused && isHintTarget,
                                isHintEvidence = !isPaused && isHintEvidence,
                                waveAlpha = waveAlpha,
                                popTriggerId = popSignal?.takeIf { it.position == pos }?.triggerId,
                                shakeTriggerId = shakeSignal?.takeIf { it.position == pos }?.triggerId,
                                enabled = !isPaused,
                                onClick = { onCellClick(pos) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }

            // 2. Crisp precision hairlines & 3x3 subgrid borders drawn in a single Canvas pass
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cellW = w / 9f
                val cellH = h / 9f
                val hairlinePx = 1.dp.toPx()
                val subgridPx = 2.2.dp.toPx()
                val outerPx = 2.8.dp.toPx()

                // Minor cell hairlines first
                for (i in 1..8) {
                    if (i % 3 != 0) {
                        val x = cellW * i
                        val y = cellH * i
                        drawLine(
                            color = boardColors.gridHairline,
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = hairlinePx
                        )
                        drawLine(
                            color = boardColors.gridHairline,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = hairlinePx
                        )
                    }
                }

                // Bold 3x3 subgrid dividers
                for (i in listOf(3, 6)) {
                    val x = cellW * i
                    val y = cellH * i
                    drawLine(
                        color = boardColors.subgridBorder,
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = subgridPx
                    )
                    drawLine(
                        color = boardColors.subgridBorder,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = subgridPx
                    )
                }

                // Outer frame
                drawRoundRect(
                    color = boardColors.outerBorder,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = outerPx)
                )
            }
        }

        // 3. Anti-peek Pause Veil
        if (isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.90f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onResumeFromPause
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Puzzle Paused",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Board hidden while timer is stopped",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    FilledTonalButton(onClick = onResumeFromPause) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Text(
                            text = "Resume Game",
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SudokuCellItem(
    cell: Cell,
    highlightedDigit: Int?,
    isSelected: Boolean,
    isPeer: Boolean,
    isMatchingDigit: Boolean,
    isConflict: Boolean,
    conflictPulseAlpha: Float,
    isHintTarget: Boolean,
    isHintEvidence: Boolean,
    waveAlpha: Float,
    popTriggerId: Long?,
    shakeTriggerId: Long?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardColors = LocalSudokuBoardColors.current

    val baseTargetColor = when {
        isHintTarget -> boardColors.hintTargetFill
        isSelected -> boardColors.selectedCellFill
        isConflict -> boardColors.conflictFill.copy(alpha = conflictPulseAlpha)
        isHintEvidence -> boardColors.hintEvidenceFill
        isMatchingDigit -> boardColors.matchingDigitFill
        isPeer -> boardColors.peerZoneFill
        else -> Color.Transparent
    }

    val animatedBg by animateColorAsState(
        targetValue = baseTargetColor,
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
        label = "cell_bg"
    )

    val scaleAnim = remember { Animatable(1f) }
    val shakeOffsetPx = remember { Animatable(0f) }

    LaunchedEffect(popTriggerId) {
        if (popTriggerId != null) {
            scaleAnim.snapTo(0.82f)
            scaleAnim.animateTo(
                targetValue = 1.16f,
                animationSpec = tween(durationMillis = 95, easing = FastOutSlowInEasing)
            )
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    LaunchedEffect(shakeTriggerId) {
        if (shakeTriggerId != null) {
            val keyframes = floatArrayOf(-11f, 10f, -7f, 5f, -2.5f, 0f)
            for (target in keyframes) {
                shakeOffsetPx.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 44, easing = LinearEasing)
                )
            }
        }
    }

    val cellDescription = buildString {
        append("Row ${cell.position.row + 1}, Column ${cell.position.col + 1}, ")
        when {
            cell.value != 0 -> {
                append("value ${cell.value}")
                if (cell.isGiven) append(", given")
                if (isConflict) append(", conflict")
            }
            cell.hasNotes -> append("has pencil notes")
            else -> append("empty")
        }
    }

    Box(
        modifier = modifier
            .background(animatedBg)
            .let { base ->
                if (waveAlpha > 0.01f) {
                    base.background(boardColors.waveHighlightFill.copy(alpha = waveAlpha * 0.85f))
                } else base
            }
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = cellDescription },
        contentAlignment = Alignment.Center
    ) {
        if (cell.value != 0) {
            val textColor = when {
                isConflict -> boardColors.conflictText
                cell.isGiven -> boardColors.givenText
                else -> boardColors.playerText
            }
            Text(
                text = cell.value.toString(),
                color = textColor,
                fontSize = 21.sp,
                fontWeight = if (cell.isGiven) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    translationX = shakeOffsetPx.value
                }
            )
        } else if (cell.notesMask != 0) {
            // Fixed 3x3 micro-grid: zero layout shift regardless of which notes are toggled
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (nRow in 0..2) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (nCol in 0..2) {
                            val noteDigit = nRow * 3 + nCol + 1
                            val present = cell.hasNote(noteDigit)
                            val emphasize = present && highlightedDigit == noteDigit
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (present) noteDigit.toString() else " ",
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp,
                                    fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Normal,
                                    color = if (emphasize) boardColors.playerText else boardColors.noteText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
