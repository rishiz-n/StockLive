package com.rishiz.stocklive.domain.model

data class WatchSymbol(val base: String, val quote: String, val name: String) {
    /** Exchange pair id, e.g. BTCUSDT. */
    val pair: String get() = base + quote
}

object DefaultWatchlist {
    val symbols = listOf(
        WatchSymbol("BTC", "USDT", "Bitcoin"),
        WatchSymbol("ETH", "USDT", "Ethereum"),
        WatchSymbol("SOL", "USDT", "Solana"),
        WatchSymbol("BNB", "USDT", "BNB"),
        WatchSymbol("XRP", "USDT", "XRP"),
        WatchSymbol("AVAX", "USDT", "Avalanche"),
        WatchSymbol("ADA", "USDT", "Cardano"),
        WatchSymbol("DOGE", "USDT", "Dogecoin"),
    )
}
