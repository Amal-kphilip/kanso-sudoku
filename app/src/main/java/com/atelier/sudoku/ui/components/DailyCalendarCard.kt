package com.atelier.sudoku.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.atelier.sudoku.ui.theme.GlassCard
import com.atelier.sudoku.ui.theme.GlassDivider
import com.atelier.sudoku.ui.theme.GlassIconButton
import com.atelier.sudoku.ui.theme.LocalGlassPalette
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DailyCalendarCard(
    yearMonth: YearMonth,
    completedDatesIso: Set<String>,
    currentDailyStreak: Int,
    today: LocalDate = LocalDate.now(),
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: ((LocalDate) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val monthTitle = "${yearMonth.month.getDisplayName(TextStyle.FULL, Locale.US)} ${yearMonth.year}"
    val firstOfMonth = yearMonth.atDay(1)
    val leadingEmptySlots = firstOfMonth.dayOfWeek.value % 7
    val daysInMonth = yearMonth.lengthOfMonth()
    val totalCells = ((leadingEmptySlots + daysInMonth + 6) / 7) * 7

    val completedInThisMonth = (1..daysInMonth).count { day ->
        yearMonth.atDay(day).toString() in completedDatesIso
    }

    GlassCard(
        cornerRadius = 24.dp,
        elevated = false,
        shadowElevation = 6.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous month",
                    onClick = onPreviousMonth,
                    size = 34.dp,
                    iconSize = 18.dp
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val meta = buildString {
                        append("$completedInThisMonth/$daysInMonth solved")
                        if (currentDailyStreak > 0) {
                            append(" · ${currentDailyStreak}d streak")
                        }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next month",
                    onClick = onNextMonth,
                    enabled = yearMonth.isBefore(YearMonth.from(today)),
                    size = 34.dp,
                    iconSize = 18.dp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            GlassDivider()
            Spacer(modifier = Modifier.height(12.dp))

            val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            Row(modifier = Modifier.fillMaxWidth()) {
                for (dayLabel in weekdays) {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val weeks = totalCells / 7
            for (week in 0 until weeks) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (dow in 0..6) {
                        val slot = week * 7 + dow
                        val dayNumber = slot - leadingEmptySlots + 1
                        if (dayNumber !in 1..daysInMonth) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        } else {
                            val date = yearMonth.atDay(dayNumber)
                            val iso = date.toString()
                            val isDone = iso in completedDatesIso
                            val isToday = date == today
                            val isFuture = date.isAfter(today)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isDone -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                            else -> if (glass.isDark) Color.White.copy(alpha = 0.05f)
                                            else Color.Black.copy(alpha = 0.035f)
                                        }
                                    )
                                    .let { m ->
                                        if (isToday && !isDone) {
                                            m.border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        } else m
                                    }
                                    .let { m ->
                                        if (!isFuture && onSelectDate != null) {
                                            m.clickable { onSelectDate(date) }
                                        } else m
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Completed $iso",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = dayNumber.toString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isFuture) {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f)
                                        } else if (isToday) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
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
