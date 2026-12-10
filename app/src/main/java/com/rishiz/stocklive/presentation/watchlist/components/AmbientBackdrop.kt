package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.rishiz.stocklive.presentation.theme.LocalAccent
import com.rishiz.stocklive.presentation.theme.LocalMotion

/**
 * A faint accent glow at the top plus two soft orbs drifting behind the content.
 * Radial gradients (no blur effect). The drift is read only inside the draw lambda.
 */
@Composable
fun AmbientBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalAccent.current
    val motion = LocalMotion.current
    val drift by rememberInfiniteTransition(label = "ambient").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(motion.orbDriftMs, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    Canvas(modifier.fillMaxSize()) {
        drawRect(
            Brush.radialGradient(
                colors = listOf(palette.accent.copy(alpha = 0.11f), Color.Transparent),
                center = Offset(size.width / 2f, 0f),
                radius = size.width * 0.95f,
            ),
        )
        val d = drift
        orb(
            palette.accent.copy(alpha = (0.30f * motion.orbAlpha).coerceAtMost(1f)),
            Offset(35.dp.toPx() + 70.dp.toPx() * d, size.height * 0.42f - 100.dp.toPx() * d),
            190.dp.toPx(),
        )
        orb(
            palette.accent2.copy(alpha = (0.32f * motion.orbAlpha).coerceAtMost(1f)),
            Offset(size.width - 40.dp.toPx() - 80.dp.toPx() * d, size.height * 0.78f - 120.dp.toPx() * d),
            200.dp.toPx(),
        )
    }
}

private fun DrawScope.orb(color: Color, center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = radius),
        radius = radius,
        center = center,
    )
}
