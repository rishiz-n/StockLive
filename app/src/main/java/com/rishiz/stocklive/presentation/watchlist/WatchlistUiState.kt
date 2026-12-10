package com.rishiz.stocklive.presentation.watchlist

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class PriceDirection { UP, DOWN, NONE }

enum class ConnectionStatus { CONNECTING, LIVE, RECONNECTING, OFFLINE }

/**
 * Render-ready row model. Strings are pre-formatted upstream so composition does no
 * formatting work, and @Immutable + structural equality lets unchanged rows skip.
 *
 * [tickId] increments on every price change and is the key that re-triggers the flash,
 * even when two consecutive ticks move in the same direction.
 */
@Immutable
data class StockUiModel(
    val symbol: String,
    val name: String,
    @DrawableRes val iconRes: Int,
    val quote: String,
    val price: String,
    val changePercent: String,
    val isDayPositive: Boolean,
    val direction: PriceDirection,
    val tickId: Long,
    val deltaText: String,
    val sparkline: List<Float>,
)

/** Timestamped prices (epoch millis) for the scrolling chart. Replaced wholesale on each update. */
@Immutable
class PriceSeries(val times: LongArray, val prices: DoubleArray) {
    val size: Int get() = times.size

    companion object {
        val Empty = PriceSeries(LongArray(0), DoubleArray(0))
    }
}

@Immutable
data class FocusUiModel(
    val stock: StockUiModel,
    val priceTag: String,
    val series: PriceSeries,
)

@Immutable
data class TradeUiModel(
    val id: Long,
    val symbol: String,
    val price: String,
    val quantity: String,
    val time: String,
    val isBuy: Boolean,
)

@Immutable
data class WatchlistUiState(
    val status: ConnectionStatus = ConnectionStatus.CONNECTING,
    /** True until the first price arrives; drives the skeleton rows. */
    val isLoading: Boolean = true,
    val stocks: List<StockUiModel> = emptyList(),
    val focus: FocusUiModel? = null,
    val selectedSymbol: String = "",
    val tape: List<TradeUiModel> = emptyList(),
    val ticksPerSecond: Int = 0,
)
