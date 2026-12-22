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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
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

private val CellOpticalTextStyle = TextStyle(
    fontFeatureSettings = "tnum",
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

/**
 * Full-bleed Swiss print 9x9 Sudoku board with dynamically scaled oversized digits,
 * high-legibility 3x3 pencil marks, sharp architectural borders, inset focus ring,
 * spring placement pops, horizontal conflict shake, and staggered completion waves.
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
    val boardShape = RoundedCornerShape(4.dp)

    val infiniteTransition = rememberInfiniteTransition(label = "conflict_pulse")
    val conflictPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "conflict_alpha"
    )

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
            val durationMs = if (completionWave.isFullPuzzle) 1000 else 560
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

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .clip(boardShape)
            .background(boardColors.boardSurface),
        contentAlignment = Alignment.Center
    ) {
        val cellSideDp = maxWidth / 9f
        // Dynamically scale numerals to ~65% of cell height for maximum print clarity
        val valueFontSize: TextUnit = (cellSideDp.value * 0.65f).coerceIn(22f, 34f).sp
        val noteFontSize: TextUnit = (cellSideDp.value * 0.275f).coerceIn(10f, 14f).sp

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
                                val staggerSpan = 0.60f
                                val cellStart = (waveRank.toFloat() / totalWaveCount.toFloat()) * staggerSpan
                                val localT = ((waveProgress.value - cellStart) / (1f - staggerSpan)).coerceIn(0f, 1f)
                                sin(localT * PI).toFloat()
                            } else 0f

                            SudokuCellItem(
                                cell = if (isPaused) cell.copy(value = 0, notesMask = 0, isConflict = false) else cell,
                                valueFontSize = valueFontSize,
                                noteFontSize = noteFontSize,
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

            // Precision Swiss Grid Lines + Selected Cell Inset Focus Ring
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cellW = w / 9f
                val cellH = h / 9f
                val hairlinePx = 0.9.dp.toPx()
                val subgridPx = 2.1.dp.toPx()
                val outerPx = 2.6.dp.toPx()

                // 1. Inner 1x1 cell hairlines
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

                // 2. Bold 3x3 subgrid block dividers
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

                // 3. Crisp inset focus border on the active cell
                if (!isPaused && preferences.highlightSelected && selectedCell != null) {
                    val focusStroke = 2.3.dp.toPx()
                    val half = focusStroke / 2f
                    drawRect(
                        color = boardColors.selectedCellStroke,
                        topLeft = Offset(selectedCell.col * cellW + half, selectedCell.row * cellH + half),
                        size = Size(cellW - focusStroke, cellH - focusStroke),
                        style = Stroke(width = focusStroke)
                    )
                }

                // 4. Outer architectural frame
                drawRoundRect(
                    color = boardColors.outerBorder,
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = outerPx)
                )
            }
        }

        // Anti-peek Pause Veil
        if (isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                    .border(2.dp, boardColors.outerBorder, boardShape)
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
                        text = "Paused",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "The board is hidden while paused",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onResumeFromPause,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface,
                            contentColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(
                            text = "Resume",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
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
    valueFontSize: TextUnit,
    noteFontSize: TextUnit,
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
        isConflict -> boardColors.conflictFill.copy(alpha = conflictPulseAlpha)
        isSelected -> boardColors.selectedCellFill
        isMatchingDigit -> boardColors.matchingDigitFill
        isHintEvidence -> boardColors.hintEvidenceFill
        isPeer -> boardColors.peerZoneFill
        else -> Color.Transparent
    }

    val animatedBg by animateColorAsState(
        targetValue = baseTargetColor,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "cell_bg"
    )

    val scaleAnim = remember { Animatable(1f) }
    val shakeOffsetPx = remember { Animatable(0f) }

    LaunchedEffect(popTriggerId) {
        if (popTriggerId != null) {
            scaleAnim.snapTo(0.84f)
            scaleAnim.animateTo(
                targetValue = 1.15f,
                animationSpec = tween(durationMillis = 85, easing = FastOutSlowInEasing)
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
                    animationSpec = tween(durationMillis = 42, easing = LinearEasing)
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
                isMatchingDigit && !isHintTarget -> boardColors.matchingDigitText
                cell.isGiven -> boardColors.givenText
                else -> boardColors.playerText
            }
            Text(
                text = cell.value.toString(),
                color = textColor,
                fontSize = valueFontSize,
                lineHeight = valueFontSize,
                fontWeight = if (cell.isGiven || isMatchingDigit) FontWeight.Bold else FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                style = CellOpticalTextStyle,
                modifier = Modifier.graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    translationX = shakeOffsetPx.value
                }
            )
        } else if (cell.notesMask != 0) {
            // Fixed 3x3 micro-grid with tight 1.dp inset and larger optical note numerals
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
            ) {
                for (nRow in 0..2) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (nCol in 0..2) {
                            val noteDigit = nRow * 3 + nCol + 1
                            val present = cell.hasNote(noteDigit)
                            val emphasize = present && highlightedDigit == noteDigit
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .let { m ->
                                        if (emphasize) {
                                            m.padding(0.5.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(boardColors.matchingDigitFill)
                                        } else m
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (present) {
                                    Text(
                                        text = noteDigit.toString(),
                                        fontSize = noteFontSize,
                                        lineHeight = noteFontSize,
                                        fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
                                        color = if (emphasize) boardColors.matchingDigitText else boardColors.noteText,
                                        textAlign = TextAlign.Center,
                                        style = CellOpticalTextStyle
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
