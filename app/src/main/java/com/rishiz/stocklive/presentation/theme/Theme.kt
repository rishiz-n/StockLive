package com.rishiz.stocklive.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.rishiz.stocklive.domain.model.AccentTheme
import com.rishiz.stocklive.domain.model.MotionMode

@Immutable
data class AccentPalette(val accent: Color, val accent2: Color)

fun AccentTheme.palette(): AccentPalette = when (this) {
    AccentTheme.ICE -> AccentPalette(Color(0xFF6FD3FF), Color(0xFF6366F1))
    AccentTheme.MINT -> AccentPalette(Color(0xFF5EEABA), Color(0xFF14B8A6))
    AccentTheme.VIOLET -> AccentPalette(Color(0xFFA98BFF), Color(0xFF6366F1))
}

val LocalAccent = staticCompositionLocalOf { AccentTheme.ICE.palette() }
val LocalMotion = staticCompositionLocalOf { MotionSpec.Calm }

@Composable
fun WatchlistTheme(
    accent: AccentTheme,
    motion: MotionMode,
    content: @Composable () -> Unit,
) {
    val palette = remember(accent) { accent.palette() }
    val spec = remember(motion) { motion.spec() }
    CompositionLocalProvider(LocalAccent provides palette, LocalMotion provides spec) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                background = WatchlistColors.Background,
                surface = WatchlistColors.Sheet,
                primary = palette.accent,
                onBackground = WatchlistColors.TextPrimary,
                onSurface = WatchlistColors.TextPrimary,
            ),
            content = content,
        )
    }
}