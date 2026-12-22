package com.atelier.sudoku.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.data.repository.DifficultyStats
import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.ui.components.DailyCalendarCard
import com.atelier.sudoku.ui.preview.PreviewSampleData
import com.atelier.sudoku.ui.theme.GlassCard
import com.atelier.sudoku.ui.theme.GlassDivider
import com.atelier.sudoku.ui.theme.GlassIconButton
import com.atelier.sudoku.ui.theme.GlassMotion
import com.atelier.sudoku.ui.theme.GlassSegmentedControl
import com.atelier.sudoku.ui.theme.KansoSudokuTheme
import com.atelier.sudoku.ui.theme.LiquidGlassBackdrop
import com.atelier.sudoku.ui.theme.LocalGlassPalette
import com.atelier.sudoku.ui.util.formatDurationSeconds
import com.atelier.sudoku.ui.viewmodel.StatsUiState
import java.time.YearMonth

@Composable
fun StatsScreen(
    state: StatsUiState,
    onBack: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onShiftMonth: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val overview = state.overview
    val activeDiffStats = overview.perDifficulty
        .firstOrNull { it.difficulty == state.selectedDifficulty }
        ?: DifficultyStats(state.selectedDifficulty, 0, 0, 0, null, null, 0)
    val glass = LocalGlassPalette.current

    LiquidGlassBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Floating Glass Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    size = 42.dp,
                    iconSize = 20.dp
                )
                Text(
                    text = "Statistics",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. 2x2 Frosted Overview Grid
                GlassCard(
                    cornerRadius = 26.dp,
                    elevated = true,
                    withFrostLayer = true,
                    shadowElevation = 10.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                        ) {
                            StatsGlassCell("Won / played", "${overview.totalWon}/${overview.totalPlayed}", null, Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 12.dp)
                                    .width(0.75.dp)
                                    .fillMaxHeight()
                                    .background(glass.divider)
                            )
                            StatsGlassCell("Win rate", "${overview.overallWinRatePercent}%", null, Modifier.weight(1f))
                        }
                        GlassDivider(modifier = Modifier.padding(horizontal = 14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                        ) {
                            StatsGlassCell("Win streak", "${overview.currentWinStreak}", "Best ${overview.bestWinStreak}", Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 12.dp)
                                    .width(0.75.dp)
                                    .fillMaxHeight()
                                    .background(glass.divider)
                            )
                            StatsGlassCell("Daily streak", "${overview.currentDailyStreak}", "Best ${overview.bestDailyStreak}", Modifier.weight(1f))
                        }
                    }
                }

                // 2. Difficulty Breakdown with Spring-Gliding Glass Segmented Control
                Text(
                    text = "By difficulty",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                GlassSegmentedControl(
                    items = Difficulty.entries,
                    selectedItem = state.selectedDifficulty,
                    itemLabel = { it.label.take(3) },
                    onSelect = onSelectDifficulty
                )

                DifficultyDetailGlassCard(stats = activeDiffStats)

                // 3. Win Rate Bar Glass Card
                WinRateGlassChartCard(perDifficulty = overview.perDifficulty)

                // 4. Recent Solve Times Trend Card
                if (overview.recentWinTimesSeconds.size >= 2) {
                    RecentTimesGlassCard(timesSeconds = overview.recentWinTimesSeconds)
                }

                // 5. Monthly Daily Calendar
                Text(
                    text = "Daily puzzles",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                DailyCalendarCard(
                    yearMonth = state.displayedMonth,
                    completedDatesIso = overview.completedDailyDates,
                    currentDailyStreak = overview.currentDailyStreak,
                    onPreviousMonth = { onShiftMonth(-1) },
                    onNextMonth = { onShiftMonth(1) }
                )

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun StatsGlassCell(
    label: String,
    value: String,
    sub: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (sub != null) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun DifficultyDetailGlassCard(stats: DifficultyStats) {
    val glass = LocalGlassPalette.current
    GlassCard(
        cornerRadius = 24.dp,
        elevated = false,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                MiniGlassStatCell("Best time", stats.bestTimeSeconds?.let { formatDurationSeconds(it) } ?: "—", Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(0.75.dp)
                        .fillMaxHeight()
                        .background(glass.divider)
                )
                MiniGlassStatCell("Avg time", stats.averageTimeSeconds?.let { formatDurationSeconds(it) } ?: "—", Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(0.75.dp)
                        .fillMaxHeight()
                        .background(glass.divider)
                )
                MiniGlassStatCell("Clean wins", stats.flawlessWins.toString(), Modifier.weight(1f))
            }
            GlassDivider(modifier = Modifier.padding(horizontal = 14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                MiniGlassStatCell("Played", stats.gamesPlayed.toString(), Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(0.75.dp)
                        .fillMaxHeight()
                        .background(glass.divider)
                )
                MiniGlassStatCell("Won", stats.gamesWon.toString(), Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(0.75.dp)
                        .fillMaxHeight()
                        .background(glass.divider)
                )
                MiniGlassStatCell("Rate", "${stats.winRatePercent}%", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniGlassStatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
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

@Composable
private fun WinRateGlassChartCard(perDifficulty: List<DifficultyStats>) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    GlassCard(
        cornerRadius = 24.dp,
        elevated = false,
        shadowElevation = 6.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Win rate",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            for (item in perDifficulty) {
                val fraction by animateFloatAsState(
                    targetValue = (item.winRatePercent / 100f).coerceIn(0f, 1f),
                    animationSpec = GlassMotion.sheetSpring(),
                    label = "bar_${item.difficulty.name}"
                )
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.difficulty.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${item.winRatePercent}% (${item.gamesWon}/${item.gamesPlayed})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(trackColor)
                    ) {
                        if (fraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(primary, secondary.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTimesGlassCard(timesSeconds: List<Long>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val dotCenterColor = MaterialTheme.colorScheme.surface
    val gridColor = LocalGlassPalette.current.divider

    GlassCard(
        cornerRadius = 24.dp,
        elevated = false,
        shadowElevation = 6.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent solve times",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Latest ${formatDurationSeconds(timesSeconds.last())}",
                    style = MaterialTheme.typography.labelSmall,
                    color = lineColor,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(lineColor.copy(alpha = 0.14f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                val maxVal = (timesSeconds.maxOrNull() ?: 1L).coerceAtLeast(1L).toFloat()
                val minVal = (timesSeconds.minOrNull() ?: 0L).toFloat()
                val span = (maxVal - minVal).coerceAtLeast(30f)

                for (g in 0..2) {
                    val y = size.height * (g / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val stepX = size.width / (timesSeconds.size - 1).coerceAtLeast(1)
                val points = timesSeconds.mapIndexed { index, sec ->
                    val normalized = (sec.toFloat() - minVal) / span
                    val x = index * stepX
                    val y = size.height - (normalized * size.height * 0.78f + size.height * 0.11f)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, size.height)
                    lineTo(points.first().x, size.height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.28f),
                            Color.Transparent
                        )
                    )
                )

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                for (pt in points) {
                    drawCircle(
                        color = lineColor,
                        radius = 4.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = dotCenterColor,
                        radius = 2.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Stats Screen - Liquid Glass")
@Composable
private fun StatsScreenPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.SLATE_INK) {
        StatsScreen(
            state = StatsUiState(
                overview = PreviewSampleData.sampleStatsOverview,
                selectedDifficulty = Difficulty.MEDIUM,
                displayedMonth = YearMonth.of(2026, 12)
            ),
            onBack = {},
            onSelectDifficulty = {},
            onShiftMonth = {}
        )
    }
}
