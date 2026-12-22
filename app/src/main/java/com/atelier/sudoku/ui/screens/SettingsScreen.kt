package com.atelier.sudoku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.data.preferences.ThemeDarkConfig
import com.atelier.sudoku.data.preferences.UserPreferences
import com.atelier.sudoku.ui.theme.KansoSudokuTheme
import java.util.Locale

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onBack: () -> Unit,
    onSelectTheme: (EditorialTheme) -> Unit,
    onSelectDarkConfig: (ThemeDarkConfig) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleShowTimer: (Boolean) -> Unit,
    onToggleMistakeLimit: (Boolean) -> Unit,
    onToggleAutoPruneNotes: (Boolean) -> Unit,
    onToggleHighlightSelected: (Boolean) -> Unit,
    onToggleHighlightPeerZones: (Boolean) -> Unit,
    onToggleHighlightMatchingDigits: (Boolean) -> Unit,
    onToggleHighlightConflicts: (Boolean) -> Unit,
    onToggleDimCompletedDigits: (Boolean) -> Unit,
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
                    text = "SETTINGS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SettingsContent(
                preferences = preferences,
                onSelectTheme = onSelectTheme,
                onSelectDarkConfig = onSelectDarkConfig,
                onToggleSound = onToggleSound,
                onToggleHaptics = onToggleHaptics,
                onToggleShowTimer = onToggleShowTimer,
                onToggleMistakeLimit = onToggleMistakeLimit,
                onToggleAutoPruneNotes = onToggleAutoPruneNotes,
                onToggleHighlightSelected = onToggleHighlightSelected,
                onToggleHighlightPeerZones = onToggleHighlightPeerZones,
                onToggleHighlightMatchingDigits = onToggleHighlightMatchingDigits,
                onToggleHighlightConflicts = onToggleHighlightConflicts,
                onToggleDimCompletedDigits = onToggleDimCompletedDigits,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        }
    }
}

@Composable
fun SettingsContent(
    preferences: UserPreferences,
    onSelectTheme: (EditorialTheme) -> Unit,
    onSelectDarkConfig: (ThemeDarkConfig) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleShowTimer: (Boolean) -> Unit,
    onToggleMistakeLimit: (Boolean) -> Unit,
    onToggleAutoPruneNotes: (Boolean) -> Unit,
    onToggleHighlightSelected: (Boolean) -> Unit,
    onToggleHighlightPeerZones: (Boolean) -> Unit,
    onToggleHighlightMatchingDigits: (Boolean) -> Unit,
    onToggleHighlightConflicts: (Boolean) -> Unit,
    onToggleDimCompletedDigits: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val boxShape = RoundedCornerShape(6.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Theme Palette Table
        SectionLabel("PALETTE")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(boxShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, boxShape)
        ) {
            EditorialTheme.entries.forEachIndexed { idx, theme ->
                ThemeTableRow(
                    theme = theme,
                    selected = preferences.theme == theme,
                    onClick = { onSelectTheme(theme) }
                )
                if (idx < EditorialTheme.entries.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        if (preferences.theme != EditorialTheme.OLED_NIGHT) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(boxShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, boxShape)
            ) {
                ThemeDarkConfig.entries.forEachIndexed { index, cfg ->
                    val active = preferences.darkConfig == cfg
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (active) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { onSelectDarkConfig(cfg) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cfg.label.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    if (index < ThemeDarkConfig.entries.lastIndex) {
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }

        // 2. Sound & Haptics
        SectionLabel("FEEDBACK")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(boxShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, boxShape)
        ) {
            SwitchTableRow("Sound Effects", preferences.soundEnabled, onToggleSound)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchTableRow("Haptics", preferences.hapticsEnabled, onToggleHaptics)
        }

        // 3. Rules & Assist
        SectionLabel("RULES & INPUT")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(boxShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, boxShape)
        ) {
            SwitchTableRow("Show Timer", preferences.showTimer, onToggleShowTimer)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchTableRow("3-Mistake Limit", preferences.mistakeLimitEnabled, onToggleMistakeLimit)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchTableRow("Auto-Prune Notes", preferences.autoPruneNotes, onToggleAutoPruneNotes)
        }

        // 4. Board Highlighting
        SectionLabel("BOARD HIGHLIGHTS")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(boxShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, boxShape)
        ) {
            SwitchTableRow("Selected Cell", preferences.highlightSelected, onToggleHighlightSelected)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchTableRow("Row, Column & Box", preferences.highlightPeerZones, onToggleHighlightPeerZones)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchTableRow("Matching Digits", preferences.highlightMatchingDigits, onToggleHighlightMatchingDigits)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchTableRow("Conflict Highlight", preferences.highlightConflicts, onToggleHighlightConflicts)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchTableRow("Dim Completed Keys", preferences.dimCompletedDigits, onToggleDimCompletedDigits)
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ThemeTableRow(
    theme: EditorialTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val (bgPreview, accentPreview) = when (theme) {
        EditorialTheme.WARM_PAPER -> Color(0xFFF6F2EA) to Color(0xFF1B4D3E)
        EditorialTheme.SLATE_INK -> Color(0xFFF1F5F9) to Color(0xFF1D4ED8)
        EditorialTheme.OLED_NIGHT -> Color(0xFF000000) to Color(0xFFE5C07B)
        EditorialTheme.DYNAMIC_COLOR -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(bgPreview, RoundedCornerShape(3.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(3.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(accentPreview, RoundedCornerShape(2.dp))
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = theme.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        if (selected) {
            Text(
                text = "ACTIVE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SwitchTableRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true, name = "Settings Screen - Swiss Slate Ink")
@Composable
private fun SettingsScreenPreview() {
    KansoSudokuTheme(editorialTheme = EditorialTheme.SLATE_INK) {
        SettingsScreen(
            preferences = UserPreferences(theme = EditorialTheme.SLATE_INK),
            onBack = {},
            onSelectTheme = {},
            onSelectDarkConfig = {},
            onToggleSound = {},
            onToggleHaptics = {},
            onToggleShowTimer = {},
            onToggleMistakeLimit = {},
            onToggleAutoPruneNotes = {},
            onToggleHighlightSelected = {},
            onToggleHighlightPeerZones = {},
            onToggleHighlightMatchingDigits = {},
            onToggleHighlightConflicts = {},
            onToggleDimCompletedDigits = {}
        )
    }
}
