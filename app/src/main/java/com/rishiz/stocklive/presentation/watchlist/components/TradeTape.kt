package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rishiz.stocklive.presentation.theme.LocalMotion
import com.rishiz.stocklive.presentation.theme.WatchlistColors
import com.rishiz.stocklive.presentation.theme.WatchlistType
import com.rishiz.stocklive.presentation.watchlist.TradeUiModel

/**
 * The last few executed trades, newest on top. New prints slide in (pushing the rest down)
 * and the bottom fades out. Colour = aggressor side: green buyer, red seller.
 */
@Composable
fun TradeTape(trades: List<TradeUiModel>, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 6.dp)
            .clipToBounds()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black,
                        0.45f to Color.Black,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    ) {
        trades.forEach { trade ->
            key(trade.id) { TapeRow(trade) }
        }
    }
}

@Composable
private fun TapeRow(trade: TradeUiModel) {
    val motion = LocalMotion.current
    val color = if (trade.isBuy) WatchlistColors.Bull else WatchlistColors.Bear
    // Starts hidden, then animates to visible the first time this print appears.
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn(tween(400)) + expandVertically(tween(400)),
    ) {
        Row(Modifier.fillMaxWidth().height(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(6.dp)) {
                if (motion.tapeGlow) drawCircle(color.copy(alpha = 0.35f), radius = size.minDimension)
                drawCircle(color)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                trade.symbol,
                style = WatchlistType.Tape.copy(fontWeight = FontWeight.Medium),
                color = Color(0xFFC9D2DE),
                modifier = Modifier.width(36.dp),
            )
            Text(trade.price, style = WatchlistType.Tape, color = color, modifier = Modifier.weight(1f))
            Text(trade.quantity, style = WatchlistType.Tape, textAlign = TextAlign.End, modifier = Modifier.width(50.dp))
            Text(
                trade.time,
                style = WatchlistType.Tape,
                color = WatchlistColors.TextTertiary,
                textAlign = TextAlign.End,
                modifier = Modifier.width(80.dp),
            )
        }
    }
}
