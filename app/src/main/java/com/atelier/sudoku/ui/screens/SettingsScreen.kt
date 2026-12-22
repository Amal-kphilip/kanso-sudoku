package com.atelier.sudoku.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atelier.sudoku.data.preferences.EditorialTheme
import com.atelier.sudoku.data.preferences.ThemeDarkConfig
import com.atelier.sudoku.data.preferences.UserPreferences
import com.atelier.sudoku.ui.theme.GlassCard
import com.atelier.sudoku.ui.theme.GlassDivider
import com.atelier.sudoku.ui.theme.GlassIconButton
import com.atelier.sudoku.ui.theme.GlassMotion
import com.atelier.sudoku.ui.theme.GlassSegmentedControl
import com.atelier.sudoku.ui.theme.KansoSudokuTheme
import com.atelier.sudoku.ui.theme.LiquidGlassBackdrop
import com.atelier.sudoku.ui.theme.LocalGlassPalette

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
    LiquidGlassBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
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
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Palette & Appearance
        GlassSectionLabel("Palette")
        GlassCard(
            cornerRadius = 24.dp,
            elevated = false,
            shadowElevation = 6.dp,
            contentPadding = PaddingValues(6.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                EditorialTheme.entries.forEachIndexed { idx, theme ->
                    ThemeGlassRow(
                        theme = theme,
                        selected = preferences.theme == theme,
                        onClick = { onSelectTheme(theme) }
                    )
                    if (idx < EditorialTheme.entries.lastIndex) {
                        GlassDivider(modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }

        if (preferences.theme != EditorialTheme.OLED_NIGHT) {
            GlassSegmentedControl(
                items = ThemeDarkConfig.entries,
                selectedItem = preferences.darkConfig,
                itemLabel = { it.label },
                onSelect = onSelectDarkConfig
            )
        }

        // 2. Sound & Haptics
        GlassSectionLabel("Feedback")
        GlassCard(
            cornerRadius = 24.dp,
            elevated = false,
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SwitchGlassRow("Sound effects", preferences.soundEnabled, onToggleSound)
                GlassDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SwitchGlassRow("Haptics", preferences.hapticsEnabled, onToggleHaptics)
            }
        }

        // 3. Rules & Input
        GlassSectionLabel("Rules & input")
        GlassCard(
            cornerRadius = 24.dp,
            elevated = false,
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SwitchGlassRow("Show timer", preferences.showTimer, onToggleShowTimer)
                GlassDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SwitchGlassRow("3-mistake limit", preferences.mistakeLimitEnabled, onToggleMistakeLimit)
                GlassDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SwitchGlassRow("Auto-prune notes", preferences.autoPruneNotes, onToggleAutoPruneNotes)
            }
        }

        // 4. Board Highlights
        GlassSectionLabel("Board highlights")
        GlassCard(
            cornerRadius = 24.dp,
            elevated = false,
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SwitchGlassRow("Selected cell", preferences.highlightSelected, onToggleHighlightSelected)
                GlassDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SwitchGlassRow("Row, column & box", preferences.highlightPeerZones, onToggleHighlightPeerZones)
                GlassDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SwitchGlassRow("Matching digits", preferences.highlightMatchingDigits, onToggleHighlightMatchingDigits)
                GlassDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SwitchGlassRow("Conflict highlight", preferences.highlightConflicts, onToggleHighlightConflicts)
                GlassDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SwitchGlassRow("Dim completed keys", preferences.dimCompletedDigits, onToggleDimCompletedDigits)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun GlassSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun ThemeGlassRow(
    theme: EditorialTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val (bgPreview, accentPreview) = when (theme) {
        EditorialTheme.WARM_PAPER -> Color(0xFFF2EFE9) to Color(0xFF0E6B53)
        EditorialTheme.SLATE_INK -> Color(0xFFECF2FA) to Color(0xFF007AFF)
        EditorialTheme.OLED_NIGHT -> Color(0xFF0A0B0D) to Color(0xFFF0CA7E)
        EditorialTheme.DYNAMIC_COLOR -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
    }

    val rowBg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.22f else 0.12f)
        } else {
            Color.Transparent
        },
        animationSpec = GlassMotion.colorSpring(),
        label = "theme_row_bg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(rowBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(bgPreview, accentPreview.copy(alpha = 0.35f)))
                    )
                    .border(
                        width = 1.dp,
                        color = if (glass.isDark) Color.White.copy(alpha = 0.26f)
                        else Color.Black.copy(alpha = 0.12f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(accentPreview)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = theme.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = theme.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun SwitchGlassRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val glass = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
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
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = if (glass.isDark) Color.White.copy(alpha = 0.85f) else Color.White,
                uncheckedTrackColor = glass.controlTrack,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Preview(showBackground = true, name = "Settings Screen - Liquid Glass")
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
