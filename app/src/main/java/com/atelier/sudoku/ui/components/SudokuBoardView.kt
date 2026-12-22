package com.atelier.sudoku.ui.components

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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.atelier.sudoku.domain.engine.AutoFillStep
import com.atelier.sudoku.domain.engine.SudokuHint
import com.atelier.sudoku.domain.model.Cell
import com.atelier.sudoku.domain.model.CellPosition
import com.atelier.sudoku.domain.model.SudokuBoard
import com.atelier.sudoku.ui.theme.GlassMaterialVariant
import com.atelier.sudoku.ui.theme.GlassMotion
import com.atelier.sudoku.ui.theme.KansoFontFamily
import com.atelier.sudoku.ui.theme.LocalGlassPalette
import com.atelier.sudoku.ui.theme.LocalSudokuBoardColors
import com.atelier.sudoku.ui.theme.opticalLiquidGlass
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
 * Crisp Liquid Glass 9x9 Sudoku board optimized for 60/120fps gameplay:
 * - Zero RenderEffect blurs on cells or board during active gameplay.
 * - Ultra-clean unselected cells separated by 0.12-alpha hairlines.
 * - Glowing, spring-gliding tinted glass pill with a crisp 1.5dp luminous border on the active cell.
 * - Masks digits/notes while paused so anti-peek stays airtight beneath the screen-level blur.
 */
@Composable
fun SudokuBoardView(
    board: SudokuBoard,
    selectedCell: CellPosition?,
    highlightedDigit: Int?,
    preferences: UserPreferences,
    isPaused: Boolean,
    activeHint: SudokuHint?,
    autoFillStep: AutoFillStep? = null,
    popSignal: CellAnimationSignal?,
    shakeSignal: CellAnimationSignal?,
    completionWave: CompletionWaveSignal?,
    onCellClick: (CellPosition) -> Unit,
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

    // Spring-gliding Liquid Glass selection lens
    val lensCol = remember { Animatable(selectedCell?.col?.toFloat() ?: 0f) }
    val lensRow = remember { Animatable(selectedCell?.row?.toFloat() ?: 0f) }
    val lensAlpha = remember { Animatable(if (selectedCell != null) 1f else 0f) }
    var hadSelection by remember { mutableStateOf(selectedCell != null) }

    LaunchedEffect(selectedCell, preferences.highlightSelected) {
        if (selectedCell != null && preferences.highlightSelected) {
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
            .opticalLiquidGlass(
                cornerRadius = 24.dp,
                variant = GlassMaterialVariant.REGULAR
            ),
        contentAlignment = Alignment.Center
    ) {
        val cellSideDp = maxWidth / 9f
        val valueFontSize: TextUnit = (cellSideDp.value * 0.64f).coerceIn(22f, 34f).sp
        val noteFontSize: TextUnit = (cellSideDp.value * 0.27f).coerceIn(10f, 14f).sp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(boardShape)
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
                                autoFillStep == null &&
                                selectedCell != null &&
                                selectedCell != pos &&
                                pos.sharesPeerUnitWith(selectedCell)
                            val isMatchingDigit = preferences.highlightMatchingDigits &&
                                autoFillStep == null &&
                                highlightedDigit != null &&
                                cell.value == highlightedDigit &&
                                !isSelected
                            val isConflict = preferences.highlightConflicts && cell.isConflict
                            val isHintTarget = activeHint?.primaryCell == pos || autoFillStep?.target == pos
                            val isHintEvidence = activeHint?.evidenceCells?.contains(pos) == true ||
                                (autoFillStep?.highlightZone?.contains(pos) == true && autoFillStep.target != pos)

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

            // 2. Single Canvas for delicate hairline grid + glowing 1.5dp spring selection pill
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cellW = w / 9f
                val cellH = h / 9f
                val hairlinePx = 0.75.dp.toPx()
                val subgridPx = 1.6.dp.toPx()

                // Delicate inner 1x1 cell hairlines (alpha = 0.12f)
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

                // Clean 3x3 subgrid dividers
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

                // Glowing, tinted translucent selection pill with crisp 1.5dp luminous border
                val alpha = lensAlpha.value
                if (!isPaused && alpha > 0.01f) {
                    val inset = 2.2.dp.toPx()
                    val radius = 10.dp.toPx()
                    val left = lensCol.value * cellW + inset
                    val top = lensRow.value * cellH + inset
                    val lensW = cellW - inset * 2f
                    val lensH = cellH - inset * 2f
                    val center = Offset(left + lensW / 2f, top + lensH / 2f)

                    // Subtle soft radial halo behind the active pill
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                boardColors.selectedCellStroke.copy(alpha = (if (glass.isDark) 0.28f else 0.18f) * alpha),
                                Color.Transparent
                            ),
                            center = center,
                            radius = cellW * 0.75f
                        ),
                        radius = cellW * 0.75f,
                        center = center
                    )

                    // Tinted translucent glass pill fill
                    drawRoundRect(
                        color = boardColors.selectedCellFill.copy(alpha = boardColors.selectedCellFill.alpha * alpha),
                        topLeft = Offset(left, top),
                        size = Size(lensW, lensH),
                        cornerRadius = CornerRadius(radius, radius)
                    )

                    // Subtle top-lip specular sheen
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = (if (glass.isDark) 0.24f else 0.50f) * alpha),
                                Color.Transparent
                            ),
                            startY = top,
                            endY = top + lensH * 0.36f
                        ),
                        topLeft = Offset(left + 1f, top + 1f),
                        size = Size(lensW - 2f, lensH * 0.36f),
                        cornerRadius = CornerRadius(radius, radius)
                    )

                    // Crisp 1.5dp luminous border
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = (if (glass.isDark) 0.75f else 0.90f) * alpha),
                                boardColors.selectedCellStroke.copy(alpha = 0.95f * alpha)
                            ),
                            startY = top,
                            endY = top + lensH
                        ),
                        topLeft = Offset(left, top),
                        size = Size(lensW, lensH),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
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
