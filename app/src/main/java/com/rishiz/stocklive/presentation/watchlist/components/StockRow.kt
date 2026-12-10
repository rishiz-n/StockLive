package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.rishiz.stocklive.presentation.theme.LocalAccent
import com.rishiz.stocklive.presentation.theme.LocalMotion
import com.rishiz.stocklive.presentation.theme.WatchlistColors
import com.rishiz.stocklive.presentation.theme.WatchlistType
import com.rishiz.stocklive.presentation.watchlist.PriceDirection
import com.rishiz.stocklive.presentation.watchlist.StockUiModel


private val RowShape = RoundedCornerShape(16.dp)

@Composable
fun StockRow(
    stock: StockUiModel,
    selected: Boolean,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAccent.current
    val motion = LocalMotion.current

    // Both animations are read ONLY in draw / layer lambdas: a tick redraws, never recomposes.
    val flash = rememberTickFlash(stock.tickId, stock.direction, motion.rowFlashMs)
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(stock.tickId) {
        if (motion.showSweep && stock.direction != PriceDirection.NONE) {
            sweep.snapTo(0f)
            sweep.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
        }
    }
    val flashColor = stock.direction.color()
    val selectedFill = animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.07f) else Color.Transparent,
        animationSpec = tween(350),
        label = "rowSelected",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RowShape)
            .clickable { onClick(stock.symbol) }
            .drawBehind { drawRect(selectedFill.value) }
            .drawWithContent {
                drawContent()
                drawBottomFlash(flash.value, sweep.value, flashColor, motion.showSweep)
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .border(1.dp, palette.accent.copy(alpha = 0.3f), CircleShape)
                .background(palette.accent.copy(alpha = 0.07f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = stock.iconRes),
                contentDescription = stock.name,
                tint = palette.accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stock.symbol, style = WatchlistType.Symbol, maxLines = 1)
            Text(stock.name, style = WatchlistType.Name, maxLines = 1)
        }
        Sparkline(
            points = stock.sparkline,
            positive = stock.isDayPositive,
            glow = motion.sparkGlow,
            modifier = Modifier.size(width = 52.dp, height = 24.dp),
        )
        Spacer(Modifier.width(12.dp))
        Box(Modifier.widthIn(min = 92.dp)) {
            Column(Modifier.align(Alignment.CenterEnd), horizontalAlignment = Alignment.End) {
                RollingPrice(
                    text = stock.price,
                    direction = stock.direction,
                    flash = { flash.value },
                    flashColor = flashColor,
                    baseColor = WatchlistColors.TextPrimary,
                    style = WatchlistType.Price,
                    travel = motion.rollTravel,
                )
                Text(
                    stock.changePercent,
                    style = WatchlistType.Change,
                    color = if (stock.isDayPositive) WatchlistColors.Bull else WatchlistColors.Bear,
                )
            }
            if (motion.showDeltaBubble) {
                DeltaBubble(
                    text = stock.deltaText,
                    tickId = stock.tickId,
                    direction = stock.direction,
                    modifier = Modifier.align(Alignment.TopEnd),
                )
            }
        }
    }
}

/** A thin line along the bottom edge that appears on a tick and fades out. */
private fun DrawScope.drawBottomFlash(flash: Float, sweep: Float, color: Color, strong: Boolean) {
    val lineH = 2.dp.toPx()
    val y = size.height - lineH
    if (flash > 0f) {
        val inset = 12.dp.toPx()
        if (strong) {
            drawRoundRect(
                color.copy(alpha = 0.25f * flash),
                topLeft = Offset(inset, y - 3.dp.toPx()),
                size = Size(size.width - inset * 2, lineH + 3.dp.toPx()),
                cornerRadius = CornerRadius(lineH),
            )
        }
        drawRoundRect(
            color.copy(alpha = flash * (if (strong) 0.9f else 0.75f)),
            topLeft = Offset(inset, y),
            size = Size(size.width - inset * 2, lineH),
            cornerRadius = CornerRadius(lineH / 2f),
        )
    }
    if (sweep > 0f && sweep < 1f) {
        val w = size.width * 0.4f
        val x = -w + sweep * (w * 3.6f)
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, color, Color.Transparent),
                startX = x,
                endX = x + w,
            ),
            topLeft = Offset(x, y),
            size = Size(w, lineH),
            alpha = 1f - sweep,
        )
    }
}

/** Lively only: the price change floats up off the price and fades. */
@Composable
private fun DeltaBubble(text: String, tickId: Long, direction: PriceDirection, modifier: Modifier = Modifier) {
    if (direction == PriceDirection.NONE || text.isEmpty()) return
    val progress = remember(tickId) { Animatable(0f) }
    LaunchedEffect(tickId) { progress.animateTo(1f, tween(900, easing = LinearOutSlowInEasing)) }
    Text(
        text,
        style = WatchlistType.Change,
        color = direction.color(),
        modifier = modifier.graphicsLayer {
            translationY = (4f - 22f * progress.value).dp.toPx()
            alpha = (1f - progress.value) * 0.95f
        },
    )
}

/** Trend line (last ~40 ticks) ending in a dot. Paths are built in drawWithCache. */
@Composable
fun Sparkline(points: List<Float>, positive: Boolean, glow: Boolean, modifier: Modifier = Modifier) {
    val color = if (positive) WatchlistColors.Bull else WatchlistColors.Bear
    Spacer(
        modifier.drawWithCache {
            val stroke = 1.5.dp.toPx()
            val n = points.size
            val line = Path()
            var endX = 0f
            var endY = 0f
            if (n >= 2) {
                val min = points.min()
                val range = (points.max() - min).takeIf { it > 0f } ?: 1f
                val usableW = size.width - 4.dp.toPx()
                val usableH = size.height - stroke * 4
                val xs = FloatArray(n) { it / (n - 1f) * usableW }
                val ys = FloatArray(n) { stroke * 2 + usableH - ((points[it] - min) / range) * usableH }
                line.catmullRom(xs, ys, n)
                endX = xs[n - 1]
                endY = ys[n - 1]
            }
            onDrawBehind {
                if (n >= 2) {
                    if (glow) {
                        drawPath(line, color.copy(alpha = 0.22f), style = Stroke(stroke * 3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    drawPath(line, color.copy(alpha = 0.9f), style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawCircle(color, radius = 2.dp.toPx(), center = Offset(endX, endY))
                }
            }
        },
    )
}

@Composable
fun SkeletonRow(modifier: Modifier = Modifier) {
    val shimmer by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "shimmer",
    )
    val block = Color.White.copy(alpha = 0.06f)
    val r = RoundedCornerShape(4.dp)
    Row(
        modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = shimmer }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(34.dp).background(block, CircleShape))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Box(Modifier.size(56.dp, 12.dp).background(block, r))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.size(84.dp, 10.dp).background(block, r))
        }
        Column(horizontalAlignment = Alignment.End) {
            Box(Modifier.size(80.dp, 12.dp).background(block, r))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.size(44.dp, 10.dp).background(block, r))
        }
    }
}
