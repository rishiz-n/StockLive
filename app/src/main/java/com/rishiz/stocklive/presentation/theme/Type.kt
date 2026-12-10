package com.rishiz.stocklive.presentation.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Tabular figures: every digit has the same width, so ticking prices never jitter. */
private const val TABULAR = "tnum"

object WatchlistType {
    val Title = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.7).sp, color = WatchlistColors.TextPrimary)
    val Subtitle = TextStyle(fontSize = 12.sp, color = WatchlistColors.TextSecondary)
    val Symbol = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = WatchlistColors.TextPrimary)
    val Name = TextStyle(fontSize = 12.sp, color = WatchlistColors.TextSecondary)
    val Label = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
    val Caption = TextStyle(fontSize = 11.sp, color = WatchlistColors.TextSecondary)
    val Price = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = TABULAR)
    val Change = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = TABULAR)
    val Hero = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Medium, letterSpacing = (-1.2).sp, fontFeatureSettings = TABULAR)
    val HeroChange = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = TABULAR)
    val Tape = TextStyle(fontSize = 11.sp, fontFeatureSettings = TABULAR, color = WatchlistColors.TextSecondary)
}