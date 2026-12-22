package com.atelier.sudoku.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.data.repository.DifficultyStats
import com.atelier.sudoku.data.repository.SavedGameSession
import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.ui.components.DailyCalendarCard
import com.atelier.sudoku.ui.preview.PreviewSampleData
import com.atelier.sudoku.ui.theme.KansoSudokuTheme
import com.atelier.sudoku.ui.util.formatDurationSeconds
import com.atelier.sudoku.ui.viewmodel.HomeUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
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
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Swiss Print Masthead
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "KANSO",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val dateStamp = runCatching {
                        LocalDate.parse(state.todayIso)
                            .format(DateTimeFormatter.ofPattern("EEE • dd MMM yyyy", Locale.US))
                            .uppercase(Locale.US)
                    }.getOrDefault(state.todayIso)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "9×9 SUDOKU • $dateStamp",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SquareHeaderAction(
                        icon = Icons.Rounded.BarChart,
                        contentDescription = "Statistics",
                        onClick = onOpenStats
                    )
                    SquareHeaderAction(
                        icon = Icons.Rounded.Tune,
                        contentDescription = "Settings",
                        onClick = onOpenSettings
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f), thickness = 1.5.dp)

            // 2. Active Board Resume Ticket (if in progress)
            AnimatedVisibility(
                visible = state.activeSession != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                state.activeSession?.let { session ->
                    ResumeTicketCard(
                        session = session,
                        showTimer = state.preferences.showTimer,
                        onContinue = onContinueGame
                    )
                }
            }

            // 3. Daily Challenge Print Row
            DailyChallengeTicket(
                todayIso = state.todayIso,
                isCompleted = state.isTodayDailyCompleted,
                dailyStreak = state.stats.currentDailyStreak,
                onPlayToday = { onStartDailyChallenge(state.todayIso) },
                onOpenCalendar = { onToggleDailyCalendar(true) }
            )

            // 4. 3-Column Stats Ledger
            StatsLedgerStrip(
                totalWon = state.stats.totalWon,
                winRatePercent = state.stats.overallWinRatePercent,
                currentStreak = state.stats.currentWinStreak,
                onClick = onOpenStats
            )

            // 5. Architectural Difficulty Table + Solid Start CTA
            DifficultyLedgerSection(
                selectedDifficulty = state.selectedDifficulty,
                perDifficultyStats = state.stats.perDifficulty,
                onSelectDifficulty = onSelectDifficulty,
                onStartNewGame = { onStartNewGame(state.selectedDifficulty) }
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (state.showDailyCalendarSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { onToggleDailyCalendar(false) },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "DAILY ARCHIVE",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select any date to play its deterministic puzzle.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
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
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun SquareHeaderAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ResumeTicketCard(
    session: SavedGameSession,
    showTimer: Boolean,
    onContinue: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = session.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "resume_progress"
    )
    val shape = RoundedCornerShape(6.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.5.dp, MaterialTheme.colorScheme.onBackground, shape)
            .clickable(onClick = onContinue)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val label = if (session.isDailyChallenge) {
                    "IN PROGRESS • DAILY ${session.dailyDateIso ?: ""}"
                } else {
                    "IN PROGRESS • ${session.difficulty.label.uppercase(Locale.US)}"
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (showTimer) {
                    Text(
                        text = formatDurationSeconds(session.elapsedSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${(animatedProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.onBackground)
                .padding(horizontal = 16.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RESUME BOARD",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.background
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.background,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun DailyChallengeTicket(
    todayIso: String,
    isCompleted: Boolean,
    dailyStreak: Int,
    onPlayToday: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    val formattedDate = runCatching {
        LocalDate.parse(todayIso)
            .format(DateTimeFormatter.ofPattern("dd MMM", Locale.US))
            .uppercase(Locale.US)
    }.getOrDefault(todayIso)

    val shape = RoundedCornerShape(6.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onPlayToday)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "DAILY PUZZLE • $formattedDate",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (dailyStreak > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${dailyStreak}D STREAK",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isCompleted) "Completed today — tap to replay" else "Deterministic daily seed • Medium",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (isCompleted) "DONE ✓" else "PLAY →",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(48.dp)
                .clickable(onClick = onOpenCalendar),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = "Daily Challenge Archive",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun StatsLedgerStrip(
    totalWon: Int,
    winRatePercent: Int,
    currentStreak: Int,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
    ) {
        LedgerMetricCell("SOLVED", totalWon.toString(), Modifier.weight(1f))
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LedgerMetricCell("WIN RATE", "$winRatePercent%", Modifier.weight(1f))
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LedgerMetricCell("STREAK", currentStreak.toString(), Modifier.weight(1f))
    }
}

@Composable
private fun LedgerMetricCell(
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
private fun DifficultyLedgerSection(
    selectedDifficulty: Difficulty,
    perDifficultyStats: List<DifficultyStats>,
    onSelectDifficulty: (Difficulty) -> Unit,
    onStartNewGame: () -> Unit
) {
    val tableShape = RoundedCornerShape(6.dp)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "SELECT DIFFICULTY",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tableShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, tableShape)
        ) {
            Difficulty.entries.forEachIndexed { index, difficulty ->
                val isSelected = difficulty == selectedDifficulty
                val bestTime = perDifficultyStats
                    .firstOrNull { it.difficulty == difficulty }
                    ?.bestTimeSeconds

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        )
                        .clickable { onSelectDifficulty(difficulty) }
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = difficulty.label.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "${difficulty.minClues}–${difficulty.maxClues} CLUES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = bestTime?.let { "BEST ${formatDurationSeconds(it)}" } ?: "—",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                if (index < Difficulty.entries.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        Button(
            onClick = onStartNewGame,
            shape = RoundedCornerShape(6.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "START ${selectedDifficulty.label.uppercase(Locale.US)} PUZZLE",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Preview(showBackground = true, name = "Home - Swiss Print Light")
@Composable
private fun HomeScreenWarmPaperPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.WARM_PAPER) {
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

@Preview(showBackground = true, name = "Home - OLED Night")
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
