package com.rishiz.stocklive.domain.model

enum class ConnectionState { CONNECTING, CONNECTED, RECONNECTING, OFFLINE }

/** Everything the market feed can tell us, independent of the exchange. */
sealed interface MarketEvent {
    data class Connection(val state: ConnectionState) : MarketEvent

    /** [isBuy] is true when the buyer was the aggressor (the trade lifted the ask). */
    data class Trade(
        val pair: String,
        val price: Double,
        val quantity: Double,
        val timeMillis: Long,
        val isBuy: Boolean,
    ) : MarketEvent

    data class DayStats(val pair: String, val openPrice: Double, val lastPrice: Double) : MarketEvent
}
