package com.rishiz.stocklive.domain.model

data class Quote(
    val symbol: WatchSymbol,
    val price: Double? = null,
    val openPrice: Double? = null,
) {
    /** 24h change in percent, or null until both prices are known. */
    val changePercent: Double?
        get() {
            val p = price ?: return null
            val o = openPrice?.takeIf { it > 0.0 } ?: return null
            return (p - o) / o * 100.0
        }
}

/** One executed trade. [id] increases monotonically, so the UI can tell which prints are new. */
data class TradePrint(
    val id: Long,
    val pair: String,
    val price: Double,
    val quantity: Double,
    val timeMillis: Long,
    val isBuy: Boolean,
)

/** Immutable state of the whole watchlist. [reduce] is a pure function: easy to unit test. */
data class WatchlistSnapshot(
    val connection: ConnectionState,
    val quotes: List<Quote>,
    val trades: List<TradePrint> = emptyList(),
    val tradeCount: Long = 0,
) {
    fun reduce(event: MarketEvent): WatchlistSnapshot = when (event) {
        is MarketEvent.Connection -> copy(connection = event.state)
        is MarketEvent.Trade -> {
            val id = tradeCount + 1
            val print = TradePrint(id, event.pair, event.price, event.quantity, event.timeMillis, event.isBuy)
            update(event.pair) { it.copy(price = event.price) }
                .copy(trades = (listOf(print) + trades).take(MAX_TRADES), tradeCount = id)
        }
        // The 1s ticker only seeds the price; it must never overwrite a fresher trade price.
        is MarketEvent.DayStats -> update(event.pair) {
            it.copy(openPrice = event.openPrice, price = it.price ?: event.lastPrice)
        }
    }

    private inline fun update(pair: String, transform: (Quote) -> Quote): WatchlistSnapshot =
        copy(quotes = quotes.map { if (it.symbol.pair == pair) transform(it) else it })

    companion object {
        const val MAX_TRADES = 8

        fun initial(symbols: List<WatchSymbol>) =
            WatchlistSnapshot(ConnectionState.CONNECTING, symbols.map { Quote(it) })
    }
}
