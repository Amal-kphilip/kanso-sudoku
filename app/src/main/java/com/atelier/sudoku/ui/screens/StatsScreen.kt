package com.atelier.sudoku.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.atelier.sudoku.ui.theme.KansoSudokuTheme
import com.atelier.sudoku.ui.util.formatDurationSeconds
import com.atelier.sudoku.ui.viewmodel.StatsUiState
import java.time.YearMonth
import java.util.Locale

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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 4.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = "STATISTICS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. 4-Cell Swiss Ledger
                val shape = RoundedCornerShape(6.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        StatsCell("WON / PLAYED", "${overview.totalWon}/${overview.totalPlayed}", null, Modifier.weight(1f))
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StatsCell("WIN RATE", "${overview.overallWinRatePercent}%", null, Modifier.weight(1f))
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        StatsCell("WIN STREAK", "${overview.currentWinStreak}", "BEST ${overview.bestWinStreak}", Modifier.weight(1f))
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StatsCell("DAILY STREAK", "${overview.currentDailyStreak}", "BEST ${overview.bestDailyStreak}", Modifier.weight(1f))
                    }
                }

                // 2. Segmented Tier Breakdown
                Text(
                    text = "DIFFICULTY BREAKDOWN",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                ) {
                    Difficulty.entries.forEachIndexed { idx, diff ->
                        val selected = diff == state.selectedDifficulty
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.surface
                                )
                                .clickable { onSelectDifficulty(diff) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = diff.label.take(3).uppercase(Locale.US),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.surface
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                        if (idx < Difficulty.entries.lastIndex) {
                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }

                DifficultyDetailLedger(stats = activeDiffStats)

                // 3. Win Rate Bar Table
                WinRateBarChartCard(perDifficulty = overview.perDifficulty)

                // 4. Recent Solve Pace
                if (overview.recentWinTimesSeconds.size >= 2) {
                    RecentTimesTrendCard(timesSeconds = overview.recentWinTimesSeconds)
                }

                // 5. Monthly Calendar
                Text(
                    text = "DAILY CHALLENGE ARCHIVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DailyCalendarCard(
                    yearMonth = state.displayedMonth,
                    completedDatesIso = overview.completedDailyDates,
                    currentDailyStreak = overview.currentDailyStreak,
                    onPreviousMonth = { onShiftMonth(-1) },
                    onNextMonth = { onShiftMonth(1) }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatsCell(
    label: String,
    value: String,
    sub: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(14.dp)) {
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
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun DifficultyDetailLedger(stats: DifficultyStats) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            MiniStatCell("BEST TIME", stats.bestTimeSeconds?.let { formatDurationSeconds(it) } ?: "—", Modifier.weight(1f))
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            MiniStatCell("AVG TIME", stats.averageTimeSeconds?.let { formatDurationSeconds(it) } ?: "—", Modifier.weight(1f))
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            MiniStatCell("CLEAN WINS", stats.flawlessWins.toString(), Modifier.weight(1f))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            MiniStatCell("PLAYED", stats.gamesPlayed.toString(), Modifier.weight(1f))
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            MiniStatCell("WON", stats.gamesWon.toString(), Modifier.weight(1f))
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            MiniStatCell("RATE", "${stats.winRatePercent}%", Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniStatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 12.dp, horizontal = 10.dp),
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
private fun WinRateBarChartCard(perDifficulty: List<DifficultyStats>) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "WIN RATE BY TIER",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        for (item in perDifficulty) {
            val fraction by animateFloatAsState(
                targetValue = (item.winRatePercent / 100f).coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                label = "bar_${item.difficulty.name}"
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.difficulty.label.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall,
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
                        .height(6.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                ) {
                    if (fraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTimesTrendCard(timesSeconds: List<Long>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val shape = RoundedCornerShape(6.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "RECENT SOLVE PACE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "LAST ${formatDurationSeconds(timesSeconds.last())}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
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
                val y = size.height - (normalized * size.height * 0.82f + size.height * 0.09f)
                Offset(x, y)
            }

            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }

            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Square,
                    join = StrokeJoin.Miter
                )
            )

            for (pt in points) {
                drawCircle(
                    color = dotColor,
                    radius = 3.5.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Stats Screen - Swiss Print")
@Composable
private fun StatsScreenPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.WARM_PAPER) {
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
