package com.atelier.sudoku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = "Preferences & Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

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
                onToggleDimCompletedDigits = onToggleDimCompletedDigits
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Editorial Theme Swatches
        SectionHeader("Editorial Theme")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (theme in EditorialTheme.entries) {
                ThemeSwatchRow(
                    theme = theme,
                    selected = preferences.theme == theme,
                    onClick = { onSelectTheme(theme) }
                )
            }
        }

        if (preferences.theme != EditorialTheme.OLED_NIGHT) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ThemeDarkConfig.entries.forEachIndexed { index, cfg ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ThemeDarkConfig.entries.size
                        ),
                        selected = preferences.darkConfig == cfg,
                        onClick = { onSelectDarkConfig(cfg) }
                    ) {
                        Text(cfg.label)
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // 2. Sound & Haptics
        SectionHeader("Sound & Tactile Haptics")
        PreferenceSwitchRow(
            title = "Acoustic Sound Effects",
            subtitle = "Wood taps, marimba plucks, and warm chord chimes",
            checked = preferences.soundEnabled,
            onCheckedChange = onToggleSound
        )
        PreferenceSwitchRow(
            title = "Tactile Haptics",
            subtitle = "Subtle ticks on selection and vibration cues on conflicts",
            checked = preferences.hapticsEnabled,
            onCheckedChange = onToggleHaptics
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // 3. Gameplay Assist & Rules
        SectionHeader("Gameplay")
        PreferenceSwitchRow(
            title = "Show Elapsed Timer",
            subtitle = "Display solve timer in the game top bar",
            checked = preferences.showTimer,
            onCheckedChange = onToggleShowTimer
        )
        PreferenceSwitchRow(
            title = "3-Mistake Challenge Limit",
            subtitle = "Prompt when 3 incorrect placements occur",
            checked = preferences.mistakeLimitEnabled,
            onCheckedChange = onToggleMistakeLimit
        )
        PreferenceSwitchRow(
            title = "Auto-Prune Pencil Marks",
            subtitle = "Automatically clear matching notes in row, column, and box",
            checked = preferences.autoPruneNotes,
            onCheckedChange = onToggleAutoPruneNotes
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // 4. Smart Highlighting
        SectionHeader("Smart Highlighting")
        PreferenceSwitchRow(
            title = "Selected Cell Focus",
            subtitle = "Tint the currently active board square",
            checked = preferences.highlightSelected,
            onCheckedChange = onToggleHighlightSelected
        )
        PreferenceSwitchRow(
            title = "Row, Column & 3×3 Box Cross-Hair",
            subtitle = "Softly shade peer units intersecting the selected cell",
            checked = preferences.highlightPeerZones,
            onCheckedChange = onToggleHighlightPeerZones
        )
        PreferenceSwitchRow(
            title = "Matching-Number Highlight",
            subtitle = "Illuminate identical digits and pencil notes across the board",
            checked = preferences.highlightMatchingDigits,
            onCheckedChange = onToggleHighlightMatchingDigits
        )
        PreferenceSwitchRow(
            title = "Gentle Conflict Pulse",
            subtitle = "Subtle coral breathing highlight on clashing entries",
            checked = preferences.highlightConflicts,
            onCheckedChange = onToggleHighlightConflicts
        )
        PreferenceSwitchRow(
            title = "Dim Completed Keypad Digits",
            subtitle = "Fade number keys once all 9 instances are validly placed",
            checked = preferences.dimCompletedDigits,
            onCheckedChange = onToggleDimCompletedDigits
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun ThemeSwatchRow(
    theme: EditorialTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val (bgPreview, accentPreview) = when (theme) {
        EditorialTheme.WARM_PAPER -> Color(0xFFFAF6F0) to Color(0xFF3E5F52)
        EditorialTheme.SLATE_INK -> Color(0xFFF3F6FA) to Color(0xFF33558B)
        EditorialTheme.OLED_NIGHT -> Color(0xFF000000) to Color(0xFFD9C39E)
        EditorialTheme.DYNAMIC_COLOR -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.tertiary
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .let { m ->
                if (selected) {
                    m.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                } else m
            }
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(bgPreview)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(accentPreview)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = theme.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = theme.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true, name = "Settings Screen - Slate Ink")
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
