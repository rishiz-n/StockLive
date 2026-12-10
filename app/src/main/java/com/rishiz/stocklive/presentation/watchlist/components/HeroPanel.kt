package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.rishiz.stocklive.presentation.theme.LocalAccent
import com.rishiz.stocklive.presentation.theme.LocalMotion
import com.rishiz.stocklive.presentation.theme.WatchlistColors
import com.rishiz.stocklive.presentation.theme.WatchlistType
import com.rishiz.stocklive.presentation.watchlist.FocusUiModel

private val PanelShape = RoundedCornerShape(24.dp)
private val PanelFill = Brush.verticalGradient(
    listOf(Color.White.copy(alpha = 0.035f), Color.White.copy(alpha = 0.008f)),
)

@Composable
fun HeroPanel(focus: FocusUiModel, modifier: Modifier = Modifier) {
    val palette = LocalAccent.current
    val motion = LocalMotion.current
    val stock = focus.stock
    val flash = rememberTickFlash(stock.tickId, stock.direction, motion.rowFlashMs + 200)

    Column(
        modifier
            .fillMaxWidth()
            .clip(PanelShape)
            .background(PanelFill)
            .border(1.dp, palette.accent.copy(alpha = 0.13f), PanelShape)
            .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(32.dp)
                    .border(1.dp, palette.accent.copy(alpha = 0.35f), CircleShape)
                    .background(palette.accent.copy(alpha = 0.08f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = stock.iconRes),
                    contentDescription = stock.name,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(stock.name, style = WatchlistType.Symbol, maxLines = 1)
                Text("${stock.symbol}/${stock.quote}", style = WatchlistType.Name)
            }
            Text(
                "Live 30s",
                style = WatchlistType.Caption,
                color = palette.accent,
                modifier = Modifier
                    .background(palette.accent.copy(alpha = 0.09f), CircleShape)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RollingPrice(
                text = stock.price,
                direction = stock.direction,
                flash = { flash.value },
                flashColor = stock.direction.color(),
                baseColor = WatchlistColors.TextHero,
                style = WatchlistType.Hero,
                travel = motion.rollTravel,
            )
            Text(
                stock.changePercent,
                style = WatchlistType.HeroChange,
                color = if (stock.isDayPositive) WatchlistColors.Bull else WatchlistColors.Bear,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        LiveChart(
            series = focus.series,
            priceTag = focus.priceTag,
            symbol = stock.symbol,
            tickId = stock.tickId,
            direction = stock.direction,
            modifier = Modifier.fillMaxWidth().height(150.dp),
        )
    }
}

@Composable
fun HeroSkeleton(modifier: Modifier = Modifier) {
    val shimmer by rememberInfiniteTransition(label = "heroSkeleton").animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1_000), RepeatMode.Reverse),
        label = "shimmer",
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(268.dp)
            .graphicsLayer { alpha = shimmer }
            .clip(PanelShape)
            .background(Color.White.copy(alpha = 0.04f)),
    )
}
