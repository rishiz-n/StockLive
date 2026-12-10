package com.rishiz.stocklive.data.remote.binance

import com.rishiz.stocklive.domain.model.WatchSymbol

internal object BinanceStreams {
    /** Binance's public market-data-only endpoint. No API key needed. */
    private const val BASE_URL = "wss://data-stream.binance.vision/stream?streams="

    /** One combined socket: aggTrade for real-time price, miniTicker (1s) for the 24h open. */
    fun combinedUrl(symbols: List<WatchSymbol>): String =
        BASE_URL + symbols.flatMap {
            val pair = it.pair.lowercase()
            listOf("${pair}@aggTrade", "${pair}@miniTicker")
        }.joinToString(separator = "/")

}