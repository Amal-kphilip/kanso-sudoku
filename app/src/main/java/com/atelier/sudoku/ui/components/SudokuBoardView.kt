package com.atelier.sudoku.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.atelier.sudoku.ui.theme.GlassCard
import com.atelier.sudoku.ui.theme.GlassMotion
import com.atelier.sudoku.ui.theme.GlassPrimaryButton
import com.atelier.sudoku.ui.theme.KansoFontFamily
import com.atelier.sudoku.ui.theme.LocalGlassPalette
import com.atelier.sudoku.ui.theme.LocalSudokuBoardColors
import com.atelier.sudoku.ui.theme.liquidGlassSurface
import com.atelier.sudoku.ui.theme.nativeBackdropBlur
import com.atelier.sudoku.ui.viewmodel.CellAnimationSignal
import com.atelier.sudoku.ui.viewmodel.CompletionWaveSignal
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private val CellOpticalTextStyle = TextStyle(
    fontFamily = KansoFontFamily,
    fontFeatureSettings = "tnum",
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

/**
 * Liquid Glass 9x9 Sudoku board designed for lag-free 60/120fps gameplay:
 * - No RenderEffect blurs on individual cells (zero cell-level GPU overdraw).
 * - Native Android 12+ RenderEffect blur activates ONLY when the board is paused.
 * - Single-Canvas spring-gliding liquid selection lens + crisp rounded grid dividers.
 * - Oversized optical digits, high-legibility 3x3 pencil marks, spring pops, conflict shake,
 *   and staggered completion waves.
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
    val glass = LocalGlassPalette.current
    val boardShape = RoundedCornerShape(24.dp)

    val infiniteTransition = rememberInfiniteTransition(label = "conflict_pulse")
    val conflictPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.68f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "conflict_alpha"
    )

    // Fluid spring-gliding selection lens (snaps on first selection, springs smoothly thereafter)
    val lensCol = remember { Animatable(selectedCell?.col?.toFloat() ?: 0f) }
    val lensRow = remember { Animatable(selectedCell?.row?.toFloat() ?: 0f) }
    val lensAlpha = remember { Animatable(if (selectedCell != null) 1f else 0f) }
    var hadSelection by remember { mutableStateOf(selectedCell != null) }

    LaunchedEffect(selectedCell, preferences.highlightSelected) {
        val show = selectedCell != null && preferences.highlightSelected
        if (show && selectedCell != null) {
            val springSpec = GlassMotion.selectionSpring<Float>()
            if (!hadSelection) {
                lensCol.snapTo(selectedCell.col.toFloat())
                lensRow.snapTo(selectedCell.row.toFloat())
                lensAlpha.animateTo(1f, springSpec)
            } else {
                launch { lensCol.animateTo(selectedCell.col.toFloat(), springSpec) }
                launch { lensRow.animateTo(selectedCell.row.toFloat(), springSpec) }
                launch { lensAlpha.animateTo(1f, springSpec) }
            }
            hadSelection = true
        } else {
            lensAlpha.animateTo(0f, tween(140))
            hadSelection = false
        }
    }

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

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .liquidGlassSurface(
                glass = glass,
                shape = boardShape,
                elevated = false,
                rimWidth = 1.2.dp,
                shadowElevation = if (glass.isDark) 16.dp else 12.dp
            )
            .background(boardColors.boardSurface, boardShape),
        contentAlignment = Alignment.Center
    ) {
        val cellSideDp = maxWidth / 9f
        // Dynamically scale numerals to ~64% of cell width for effortless legibility
        val valueFontSize: TextUnit = (cellSideDp.value * 0.64f).coerceIn(22f, 34f).sp
        val noteFontSize: TextUnit = (cellSideDp.value * 0.27f).coerceIn(10f, 14f).sp

        // Board grid layer — native RenderEffect blur activates ONLY while paused (null during play)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(boardShape)
                .nativeBackdropBlur(active = isPaused, radius = 22.dp)
        ) {
            // 1. Lightweight 9x9 cell grid (zero blurs per cell)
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

            // 2. Single Canvas for grid lines + spring-gliding liquid glass selection lens
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cellW = w / 9f
                val cellH = h / 9f
                val hairlinePx = 0.85.dp.toPx()
                val subgridPx = 1.9.dp.toPx()

                // Inner 1x1 hairlines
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

                // 3x3 subgrid dividers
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

                // Spring-gliding Liquid Glass selection lens
                val alpha = lensAlpha.value
                if (!isPaused && alpha > 0.01f) {
                    val inset = 2.dp.toPx()
                    val radius = 10.dp.toPx()
                    val left = lensCol.value * cellW + inset
                    val top = lensRow.value * cellH + inset
                    val lensW = cellW - inset * 2f
                    val lensH = cellH - inset * 2f

                    // Translucent liquid lens fill
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                boardColors.selectedCellFill.copy(alpha = boardColors.selectedCellFill.alpha * 1.15f * alpha),
                                boardColors.selectedCellFill.copy(alpha = boardColors.selectedCellFill.alpha * 0.65f * alpha)
                            ),
                            startY = top,
                            endY = top + lensH
                        ),
                        topLeft = Offset(left, top),
                        size = Size(lensW, lensH),
                        cornerRadius = CornerRadius(radius, radius)
                    )

                    // Top specular reflection highlight inside lens
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = (if (glass.isDark) 0.24f else 0.55f) * alpha),
                                Color.Transparent
                            ),
                            startY = top,
                            endY = top + lensH * 0.45f
                        ),
                        topLeft = Offset(left + 1f, top + 1f),
                        size = Size(lensW - 2f, lensH * 0.45f),
                        cornerRadius = CornerRadius(radius, radius)
                    )

                    // Crisp luminous accent stroke
                    drawRoundRect(
                        color = boardColors.selectedCellStroke.copy(alpha = 0.92f * alpha),
                        topLeft = Offset(left, top),
                        size = Size(lensW, lensH),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }

        // Frosted Liquid Glass Pause Veil over the RenderEffect-blurred board
        AnimatedVisibility(
            visible = isPaused,
            enter = fadeIn(tween(180)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = GlassMotion.sheetSpring()
            ),
            exit = fadeOut(tween(140)) + scaleOut(
                targetScale = 0.96f,
                animationSpec = GlassMotion.sheetSpring()
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(boardShape)
                    .background(
                        if (glass.isDark) Color.Black.copy(alpha = 0.34f)
                        else Color.White.copy(alpha = 0.32f)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onResumeFromPause
                    ),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    cornerRadius = 26.dp,
                    elevated = true,
                    withFrostLayer = true,
                    shadowElevation = 14.dp,
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 24.dp),
                    modifier = Modifier.padding(horizontal = 28.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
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
                        Spacer(modifier = Modifier.height(20.dp))
                        GlassPrimaryButton(
                            text = "Resume",
                            onClick = onResumeFromPause,
                            height = 46.dp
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

    // Note: selected cell fill is rendered by the spring-gliding lens in the board Canvas,
    // keeping cell recompositions super clean and fluid!
    val baseTargetColor = when {
        isHintTarget -> boardColors.hintTargetFill
        isConflict -> boardColors.conflictFill.copy(alpha = conflictPulseAlpha)
        isHintEvidence -> boardColors.hintEvidenceFill
        isPeer -> boardColors.peerZoneFill
        else -> Color.Transparent
    }

    val animatedBg by animateColorAsState(
        targetValue = baseTargetColor,
        animationSpec = GlassMotion.colorSpring(),
        label = "cell_bg"
    )

    val scaleAnim = remember { Animatable(1f) }
    val shakeOffsetPx = remember { Animatable(0f) }

    LaunchedEffect(popTriggerId) {
        if (popTriggerId != null) {
            scaleAnim.snapTo(0.76f)
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.46f,
                    stiffness = 440f
                )
            )
        }
    }

    LaunchedEffect(shakeTriggerId) {
        if (shakeTriggerId != null) {
            shakeOffsetPx.snapTo(-14f)
            shakeOffsetPx.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.28f,
                    stiffness = 950f
                )
            )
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
            val showMatchPill = isMatchingDigit && !isConflict && !isHintTarget
            val textColor = when {
                isConflict -> boardColors.conflictText
                showMatchPill -> boardColors.matchingDigitText
                cell.isGiven -> boardColors.givenText
                else -> boardColors.playerText
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .let { m ->
                        if (showMatchPill) {
                            m.clip(RoundedCornerShape(9.dp))
                                .background(boardColors.matchingDigitFill)
                        } else m
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cell.value.toString(),
                    color = textColor,
                    fontSize = valueFontSize,
                    lineHeight = valueFontSize,
                    fontWeight = if (cell.isGiven || showMatchPill) FontWeight.Bold else FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    style = CellOpticalTextStyle,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        translationX = shakeOffsetPx.value
                    }
                )
            }
        } else if (cell.notesMask != 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.5.dp)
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
                                                .clip(RoundedCornerShape(3.dp))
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
