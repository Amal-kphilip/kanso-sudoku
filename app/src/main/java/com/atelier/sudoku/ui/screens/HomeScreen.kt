package com.atelier.sudoku.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.data.repository.DifficultyStats
import com.atelier.sudoku.data.repository.SavedGameSession
import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.ui.components.DailyCalendarCard
import com.atelier.sudoku.ui.preview.PreviewSampleData
import com.atelier.sudoku.ui.theme.GlassBottomSheetOverlay
import com.atelier.sudoku.ui.theme.GlassCard
import com.atelier.sudoku.ui.theme.GlassDivider
import com.atelier.sudoku.ui.theme.GlassIconButton
import com.atelier.sudoku.ui.theme.GlassMotion
import com.atelier.sudoku.ui.theme.GlassPrimaryButton
import com.atelier.sudoku.ui.theme.KansoSudokuTheme
import com.atelier.sudoku.ui.theme.LiquidGlassBackdrop
import com.atelier.sudoku.ui.theme.LocalGlassPalette
import com.atelier.sudoku.ui.theme.liquidGlassSurface
import com.atelier.sudoku.ui.util.formatDurationSeconds
import com.atelier.sudoku.ui.viewmodel.HomeUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    state: HomeUiState,
    onSelectDifficulty: (Difficulty) -> Unit,
    onStartNewGame: (Difficulty) -> Unit,
    onContinueGame: () -> Unit,
    onStartDailyChallenge: (String) -> Unit,
    onToggleDailyCalendar: (Boolean) -> Unit,
    onShiftCalendarMonth: (Long) -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current

    BackHandler(enabled = state.showDailyCalendarSheet) {
        onToggleDailyCalendar(false)
    }

    LiquidGlassBackdrop(
        modifier = modifier,
        overlayBlurActive = state.showDailyCalendarSheet,
        overlayBlurRadius = 20.dp,
        overlay = {
            GlassBottomSheetOverlay(
                visible = state.showDailyCalendarSheet,
                onDismissRequest = { onToggleDailyCalendar(false) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Past daily puzzles",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Pick a day to play that day's puzzle.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        GlassIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Close calendar",
                            onClick = { onToggleDailyCalendar(false) },
                            size = 34.dp,
                            iconSize = 17.dp
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    DailyCalendarCard(
                        yearMonth = state.displayedCalendarMonth,
                        completedDatesIso = state.stats.completedDailyDates,
                        currentDailyStreak = state.stats.currentDailyStreak,
                        today = runCatching { LocalDate.parse(state.todayIso) }.getOrElse { LocalDate.now() },
                        onPreviousMonth = { onShiftCalendarMonth(-1) },
                        onNextMonth = { onShiftCalendarMonth(1) },
                        onSelectDate = { date ->
                            onToggleDailyCalendar(false)
                            onStartDailyChallenge(date.toString())
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. iOS-inspired Floating Masthead
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Kanso",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val dateStamp = runCatching {
                        LocalDate.parse(state.todayIso)
                            .format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.US))
                    }.getOrDefault(state.todayIso)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = dateStamp,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Floating glass action cluster
                Row(
                    modifier = Modifier
                        .liquidGlassSurface(
                            glass = glass,
                            shape = CircleShape,
                            elevated = true,
                            rimWidth = 1.dp
                        )
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconButton(
                        icon = Icons.Rounded.BarChart,
                        contentDescription = "Statistics",
                        onClick = onOpenStats,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    GlassIconButton(
                        icon = Icons.Rounded.Tune,
                        contentDescription = "Settings",
                        onClick = onOpenSettings,
                        size = 40.dp,
                        iconSize = 19.dp
                    )
                }
            }

            // 2. Continue Game Liquid Glass Card (with Progress Ring)
            AnimatedVisibility(
                visible = state.activeSession != null,
                enter = fadeIn() + expandVertically(animationSpec = GlassMotion.sheetSpring()),
                exit = fadeOut() + shrinkVertically(animationSpec = GlassMotion.sheetSpring())
            ) {
                state.activeSession?.let { session ->
                    ResumeGlassCard(
                        session = session,
                        showTimer = state.preferences.showTimer,
                        onContinue = onContinueGame
                    )
                }
            }

            // 3. Daily Puzzle Floating Glass Card
            DailyGlassCard(
                todayIso = state.todayIso,
                isCompleted = state.isTodayDailyCompleted,
                dailyStreak = state.stats.currentDailyStreak,
                onPlayToday = { onStartDailyChallenge(state.todayIso) },
                onOpenCalendar = { onToggleDailyCalendar(true) }
            )

            // 4. Quick Stats Floating Glass Strip
            StatsGlassStrip(
                totalWon = state.stats.totalWon,
                winRatePercent = state.stats.overallWinRatePercent,
                currentStreak = state.stats.currentWinStreak,
                onClick = onOpenStats
            )

            // 5. Inset-Grouped Difficulty Selector + Luminous Primary CTA
            DifficultyGlassSection(
                selectedDifficulty = state.selectedDifficulty,
                perDifficultyStats = state.stats.perDifficulty,
                onSelectDifficulty = onSelectDifficulty,
                onStartNewGame = { onStartNewGame(state.selectedDifficulty) }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ResumeGlassCard(
    session: SavedGameSession,
    showTimer: Boolean,
    onContinue: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = session.progress.coerceIn(0f, 1f),
        animationSpec = GlassMotion.sheetSpring(),
        label = "resume_progress"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "resume_card_press"
    )
    val primary = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    GlassCard(
        cornerRadius = 26.dp,
        elevated = true,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onContinue
            )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 5.dp.toPx()
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = primary,
                                startAngle = -90f,
                                sweepAngle = (animatedProgress.coerceAtLeast(0.04f)) * 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "${(animatedProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column {
                        Text(
                            text = "Continue game",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val subtitle = if (session.isDailyChallenge) {
                            "Daily puzzle · ${session.dailyDateIso ?: ""}"
                        } else {
                            "${session.difficulty.label} difficulty"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (showTimer) {
                    Text(
                        text = formatDurationSeconds(session.elapsedSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                }
            }

            GlassPrimaryButton(
                text = "Continue",
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = onContinue,
                height = 48.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DailyGlassCard(
    todayIso: String,
    isCompleted: Boolean,
    dailyStreak: Int,
    onPlayToday: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val formattedDate = runCatching {
        LocalDate.parse(todayIso)
            .format(DateTimeFormatter.ofPattern("d MMM", Locale.US))
    }.getOrDefault(todayIso)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "daily_card_press"
    )

    GlassCard(
        cornerRadius = 24.dp,
        elevated = false,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onPlayToday
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Daily puzzle · $formattedDate",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (dailyStreak > 0) {
                            Text(
                                text = "$dailyStreak-day streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isCompleted) "Solved. Tap to play it again." else "Medium · same puzzle for everyone today",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.primary
                        )
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isCompleted) "Done" else "Play",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCompleted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .height(30.dp)
                    .background(glass.divider)
            )

            Spacer(modifier = Modifier.width(10.dp))

            GlassIconButton(
                icon = Icons.Rounded.CalendarMonth,
                contentDescription = "Past daily puzzles",
                onClick = onOpenCalendar,
                size = 38.dp,
                iconSize = 18.dp
            )
        }
    }
}

@Composable
private fun StatsGlassStrip(
    totalWon: Int,
    winRatePercent: Int,
    currentStreak: Int,
    onClick: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = GlassMotion.pressSpring(),
        label = "stats_strip_press"
    )

    GlassCard(
        cornerRadius = 22.dp,
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 4.dp)
        ) {
            MetricGlassCell("Solved", totalWon.toString(), Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(0.75.dp)
                    .fillMaxHeight()
                    .background(glass.divider)
            )
            MetricGlassCell("Win rate", "$winRatePercent%", Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(0.75.dp)
                    .fillMaxHeight()
                    .background(glass.divider)
            )
            MetricGlassCell("Streak", currentStreak.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricGlassCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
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
private fun DifficultyGlassSection(
    selectedDifficulty: Difficulty,
    perDifficultyStats: List<DifficultyStats>,
    onSelectDifficulty: (Difficulty) -> Unit,
    onStartNewGame: () -> Unit
) {
    val glass = LocalGlassPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "New game",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        GlassCard(
            cornerRadius = 24.dp,
            elevated = false,
            contentPadding = PaddingValues(6.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Difficulty.entries.forEachIndexed { index, difficulty ->
                    val isSelected = difficulty == selectedDifficulty
                    val bestTime = perDifficultyStats
                        .firstOrNull { it.difficulty == difficulty }
                        ?.bestTimeSeconds

                    val rowBg by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.22f else 0.14f)
                        } else {
                            Color.Transparent
                        },
                        animationSpec = GlassMotion.colorSpring(),
                        label = "diff_row_bg"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(rowBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectDifficulty(difficulty) }
                            )
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = difficulty.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = difficulty.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = bestTime?.let { "Best ${formatDurationSeconds(it)}" } ?: "—",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = "${difficulty.minClues}–${difficulty.maxClues} clues",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (index < Difficulty.entries.lastIndex) {
                        GlassDivider(modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }

        GlassPrimaryButton(
            text = "Start ${selectedDifficulty.label.lowercase(Locale.US)} game",
            onClick = onStartNewGame,
            height = 56.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, name = "Home - Liquid Glass Light")
@Composable
private fun HomeScreenWarmPaperPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.SLATE_INK) {
        HomeScreen(
            state = PreviewSampleData.sampleHomeState,
            onSelectDifficulty = {},
            onStartNewGame = {},
            onContinueGame = {},
            onStartDailyChallenge = {},
            onToggleDailyCalendar = {},
            onShiftCalendarMonth = {},
            onOpenStats = {},
            onOpenSettings = {}
        )
    }
}

@Preview(showBackground = true, name = "Home - Liquid Glass Dark")
@Composable
private fun HomeScreenOledPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.OLED_NIGHT) {
        HomeScreen(
            state = PreviewSampleData.sampleHomeState,
            onSelectDifficulty = {},
            onStartNewGame = {},
            onContinueGame = {},
            onStartDailyChallenge = {},
            onToggleDailyCalendar = {},
            onShiftCalendarMonth = {},
            onOpenStats = {},
            onOpenSettings = {}
        )
    }
}
