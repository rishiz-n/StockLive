package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.rishiz.stocklive.presentation.theme.LocalAccent
import com.rishiz.stocklive.presentation.theme.WatchlistColors
import com.rishiz.stocklive.presentation.theme.WatchlistType
import com.rishiz.stocklive.presentation.watchlist.ConnectionStatus

@Composable
fun MarketsHeader(
    status: ConnectionStatus,
    pairCount: Int,
    ticksPerSecond: Int,
    onAppearanceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text("Markets", style = WatchlistType.Title)
            Text(
                if (pairCount > 0) "Binance Spot • $pairCount pairs" else "Binance Spot",
                style = WatchlistType.Subtitle,
            )
        }
        StatusChip(status, ticksPerSecond)
        AppearanceButton(onAppearanceClick)
    }
}

@Composable
private fun StatusChip(status: ConnectionStatus, ticksPerSecond: Int) {
    val accent = LocalAccent.current.accent
    val (label, color) = when (status) {
        ConnectionStatus.LIVE -> "$ticksPerSecond ticks/s" to accent
        ConnectionStatus.CONNECTING -> "Connecting" to accent
        ConnectionStatus.RECONNECTING -> "Reconnecting" to WatchlistColors.Warning
        ConnectionStatus.OFFLINE -> "Offline" to WatchlistColors.Bear
    }
    Row(
        modifier = Modifier.background(color.copy(alpha = 0.06f), CircleShape)
            .border(1.dp, color.copy(alpha = 0.22f), CircleShape)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PulseDot(color, active = status != ConnectionStatus.OFFLINE)
        Spacer(Modifier.width(8.dp))
        Text(label, style = WatchlistType.Label, color = color, maxLines = 1)
    }
}

@Composable
private fun PulseDot(color: Color, active: Boolean) {
    val pulse by rememberInfiniteTransition(label = "dot").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2_000, easing = LinearOutSlowInEasing)),
        label = "pulse",
    )
    Canvas(Modifier.size(7.dp)) {
        if (active) {
            drawCircle(color.copy(alpha = 0.7f * (1f - pulse)), radius = size.minDimension / 2f * (1f + pulse * 2f))
        }
        drawCircle(color)
    }
}

/** Standard Material 3 IconButton with Tune sliders icon and 48dp touch target. */
@Composable
private fun AppearanceButton(onClick: () -> Unit) {
    val accent = LocalAccent.current.accent
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .border(1.dp, accent.copy(alpha = 0.22f), CircleShape)
            .background(accent.copy(alpha = 0.06f), CircleShape),
    ) {
        Canvas(Modifier.size(18.dp)) {
            val w = size.width
            val gap = 5.dp.toPx()
            val top = size.height / 2f - gap
            val knobs = floatArrayOf(0.7f, 0.3f, 0.6f)
            for (i in 0..2) {
                val y = top + gap * i
                drawLine(
                    color = WatchlistColors.TextSecondary,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = accent,
                    radius = 2.2.dp.toPx(),
                    center = Offset(w * knobs[i], y),
                )
            }
        }
    }
}
