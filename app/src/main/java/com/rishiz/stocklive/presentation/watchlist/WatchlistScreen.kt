package com.rishiz.stocklive.presentation.watchlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rishiz.stocklive.domain.model.AccentTheme
import com.rishiz.stocklive.domain.model.MotionMode
import com.rishiz.stocklive.domain.model.UiPreferences
import com.rishiz.stocklive.presentation.watchlist.components.SkeletonRow
import com.rishiz.stocklive.presentation.watchlist.components.StockRow
import com.rishiz.stocklive.presentation.watchlist.components.AmbientBackdrop
import com.rishiz.stocklive.presentation.watchlist.components.AppearanceSheet
import com.rishiz.stocklive.presentation.watchlist.components.HeroPanel
import com.rishiz.stocklive.presentation.watchlist.components.HeroSkeleton
import com.rishiz.stocklive.presentation.watchlist.components.MarketsHeader
import com.rishiz.stocklive.presentation.theme.WatchlistColors
import com.rishiz.stocklive.presentation.theme.WatchlistTheme
import com.rishiz.stocklive.presentation.util.getDrawableIdForCoin
import com.rishiz.stocklive.presentation.watchlist.components.TradeTape

/** Stateless: renders [state], reports intents up. No business logic lives here. */
@Composable
fun WatchlistScreen(
    state: WatchlistUiState,
    preferences: UiPreferences,
    onSymbolSelected: (String) -> Unit,
    onAccentSelected: (AccentTheme) -> Unit,
    onMotionSelected: (MotionMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAppearance by rememberSaveable { mutableStateOf(false) }

    Box(modifier.fillMaxSize().background(WatchlistColors.Background)) {
        AmbientBackdrop()
        LazyColumn(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item(key = "header", contentType = "header") {
                MarketsHeader(
                    status = state.status,
                    pairCount = state.stocks.size,
                    ticksPerSecond = state.ticksPerSecond,
                    onAppearanceClick = { showAppearance = true },
                )
            }
            item(key = "hero", contentType = "hero") {
                Box(Modifier.padding(top = 14.dp, bottom = 8.dp)) {
                    val focus = state.focus
                    if (focus != null) HeroPanel(focus) else HeroSkeleton()
                }
            }
            item(key = "tape", contentType = "tape") {
                TradeTape(state.tape, Modifier.padding(bottom = 8.dp))
            }
            if (state.isLoading) {
                items(count = 6, key = { "skeleton_$it" }, contentType = { "skeleton" }) { SkeletonRow() }
            } else {
                items(state.stocks, key = { it.symbol }, contentType = { "stock" }) { stock ->
                    StockRow(
                        stock = stock,
                        selected = stock.symbol == state.selectedSymbol,
                        onClick = onSymbolSelected,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
        if (showAppearance) {
            AppearanceSheet(
                preferences = preferences,
                onAccentSelected = onAccentSelected,
                onMotionSelected = onMotionSelected,
                onDismiss = { showAppearance = false },
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF05070B)
@Composable
private fun WatchlistScreenPreview() {
    val rows = listOf(
        StockUiModel("BTC", "Bitcoin", getDrawableIdForCoin("BTC"), "USDT", "$67,421.18", "+2.14%", true, PriceDirection.UP, 1, "+12.40", listOf(1f, 1.2f, 1.1f, 1.4f, 1.6f)),
        StockUiModel("ETH", "Ethereum", getDrawableIdForCoin("ETH"), "USDT", "$3,518.40", "-0.82%", false, PriceDirection.DOWN, 1, "\u22120.90", listOf(1.6f, 1.4f, 1.5f, 1.2f, 1.1f)),
        StockUiModel("SOL", "Solana", getDrawableIdForCoin("SOL"), "USDT", "$168.32", "+4.61%", true, PriceDirection.NONE, 0, "", listOf(1f, 1.1f, 1.3f, 1.2f, 1.5f)),
    )
    val now = System.currentTimeMillis()
    val series = PriceSeries(
        LongArray(20) { now - (20 - it) * 1_500L },
        DoubleArray(20) { 67_380.0 + it * 2.1 + (it % 3) * 3 },
    )
    WatchlistTheme(AccentTheme.ICE, MotionMode.CALM) {
        WatchlistScreen(
            state = WatchlistUiState(
                status = ConnectionStatus.LIVE,
                isLoading = false,
                stocks = rows,
                focus = FocusUiModel(rows[0], "67,421.2", series),
                selectedSymbol = "BTC",
                tape = listOf(TradeUiModel(3, "BTC", "67,421.18", "0.042", "12:04:33.412", true)),
                ticksPerSecond = 9,
            ),
            preferences = UiPreferences(),
            onSymbolSelected = {},
            onAccentSelected = {},
            onMotionSelected = {},
        )
    }
}
