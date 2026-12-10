package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import com.rishiz.stocklive.presentation.watchlist.PriceDirection
import kotlin.math.abs

private val RollEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Price where only the characters that changed roll into place: upward on a rise, downward
 * on a fall. Each character owns its animation, and characters are keyed from the right so
 * the last digit is always the same slot, even when the price gains a digit.
 *
 * [travel] is how far a digit travels, as a fraction of its height (set by the motion mode).
 * The roll runs in the layer phase and the tint in a ColorProducer, so a tick recomposes at
 * most the characters whose value changed.
 */
@Composable
fun RollingPrice(
    text: String,
    direction: PriceDirection,
    flash: () -> Float,
    flashColor: Color,
    baseColor: Color,
    style: TextStyle,
    travel: Float,
    modifier: Modifier = Modifier,
) {
    Row(modifier) {
        text.forEachIndexed { index, char ->
            key(text.length - index) {
                RollingChar(char, direction, flash, flashColor, baseColor, style, travel)
            }
        }
    }
}

@Composable
private fun RollingChar(
    char: Char,
    direction: PriceDirection,
    flash: () -> Float,
    flashColor: Color,
    baseColor: Color,
    style: TextStyle,
    travel: Float,
) {
    val slide = remember { Animatable(0f) }
    val firstComposition = remember { booleanArrayOf(true) }

    LaunchedEffect(char) {
        if (firstComposition[0]) {
            firstComposition[0] = false
            return@LaunchedEffect
        }
        if (direction == PriceDirection.NONE) return@LaunchedEffect
        // Rise: the new digit enters from below (+). Fall: from above (-).
        slide.snapTo(if (direction == PriceDirection.UP) 1f else -1f)
        slide.animateTo(0f, tween(durationMillis = 550, easing = RollEasing))
    }

    BasicText(
        text = char.toString(),
        style = style,
        maxLines = 1,
        color = { lerp(baseColor, flashColor, flash()) },
        modifier = Modifier.graphicsLayer {
            translationY = slide.value * size.height * travel
            alpha = 1f - 0.75f * abs(slide.value).coerceAtMost(1f)
        },
    )
}
