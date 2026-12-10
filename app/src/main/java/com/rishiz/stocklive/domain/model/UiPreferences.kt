package com.rishiz.stocklive.domain.model

enum class AccentTheme(val label: String) { ICE("Ice"), MINT("Mint"), VIOLET("Violet") }

enum class MotionMode(val label: String, val description: String) {
    CALM("Calm", "Subtle & clean updates"),
    LIVELY("Lively", "Flashes, bubbles & glow"),
}

data class UiPreferences(
    val accent: AccentTheme = AccentTheme.ICE,
    val motion: MotionMode = MotionMode.CALM,
)
