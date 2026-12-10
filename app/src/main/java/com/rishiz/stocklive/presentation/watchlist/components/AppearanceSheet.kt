package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rishiz.stocklive.domain.model.AccentTheme
import com.rishiz.stocklive.domain.model.MotionMode
import com.rishiz.stocklive.domain.model.UiPreferences
import com.rishiz.stocklive.presentation.theme.LocalAccent
import com.rishiz.stocklive.presentation.theme.WatchlistColors
import com.rishiz.stocklive.presentation.theme.WatchlistType
import com.rishiz.stocklive.presentation.theme.palette

/** Motion (Calm / Lively) and accent (Ice / Mint / Violet). Changes apply live behind the sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSheet(
    preferences: UiPreferences,
    onAccentSelected: (AccentTheme) -> Unit,
    onMotionSelected: (MotionMode) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = WatchlistColors.Sheet,
        contentColor = WatchlistColors.TextPrimary,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding(),
        ) {
            Text("Appearance", style = WatchlistType.Title)
            Spacer(Modifier.height(20.dp))

            SectionLabel("Motion")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MotionMode.entries.forEach { mode ->
                    OptionCard(
                        title = mode.label,
                        subtitle = mode.description,
                        selected = mode == preferences.motion,
                        onClick = { onMotionSelected(mode) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionLabel("Accent")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AccentTheme.entries.forEach { theme ->
                    AccentChip(
                        theme = theme,
                        selected = theme == preferences.accent,
                        onClick = { onAccentSelected(theme) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = WatchlistType.Caption, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun OptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalAccent.current.accent
    val border by animateColorAsState(
        if (selected) accent else Color.White.copy(alpha = 0.10f), tween(250), label = "optBorder",
    )
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.08f) else Color.Transparent)
            .border(1.dp, border, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(14.dp),
    ) {
        Text(title, style = WatchlistType.Symbol, color = if (selected) accent else WatchlistColors.TextPrimary)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, style = WatchlistType.Name)
    }
}

@Composable
private fun AccentChip(
    theme: AccentTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = theme.palette().accent
    val border by animateColorAsState(
        if (selected) color else Color.White.copy(alpha = 0.10f), tween(250), label = "chipBorder",
    )
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .clip(shape)
            .background(if (selected) color.copy(alpha = 0.08f) else Color.Transparent)
            .border(1.dp, border, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(
            theme.label,
            style = WatchlistType.Label,
            color = if (selected) color else WatchlistColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
    }
}
