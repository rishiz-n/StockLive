package com.rishiz.stocklive.data.remote.binance

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AggTradeDto(
    @SerialName("s") val symbol: String,
    @SerialName("p") val price: String,
    @SerialName("q") val quantity: String,
    @SerialName("T") val tradeTime: Long,
    /** True when the buyer is the maker, i.e. the seller was the aggressor. */
    @SerialName("m") val buyerIsMaker: Boolean,
)

@Serializable
internal data class MiniTickerDto(
    @SerialName("s") val symbol: String,
    @SerialName("c") val closePrice: String,
    @SerialName("o") val openPrice: String,
)
