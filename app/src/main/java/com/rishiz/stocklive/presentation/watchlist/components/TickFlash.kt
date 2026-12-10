package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.rishiz.stocklive.presentation.theme.WatchlistColors
import com.rishiz.stocklive.presentation.watchlist.PriceDirection

internal fun PriceDirection.color(): Color = when (this) {
    PriceDirection.UP -> WatchlistColors.Bull
    PriceDirection.DOWN -> WatchlistColors.Bear
    PriceDirection.NONE -> WatchlistColors.TextPrimary
}

/**
 * Flash intensity 1f -> 0f, restarted on every tick. Callers must read `.value` ONLY inside
 * draw / layer / ColorProducer lambdas so the animation redraws but never recomposes.
 */
@Composable
internal fun rememberTickFlash(
    tickId: Long,
    direction: PriceDirection,
    durationMs: Int,
): Animatable<Float, AnimationVector1D> {
    val flash = remember { Animatable(0f) }
    LaunchedEffect(tickId) {
        if (direction != PriceDirection.NONE) {
            flash.snapTo(1f)
            flash.animateTo(0f, tween(durationMs, easing = FastOutSlowInEasing))
        }
    }
    return flash
}
