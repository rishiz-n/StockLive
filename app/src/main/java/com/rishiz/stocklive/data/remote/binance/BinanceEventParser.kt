package com.rishiz.stocklive.data.remote.binance


import com.rishiz.stocklive.domain.model.MarketEvent
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

/** Maps raw combined-stream frames to domain events. Unknown or malformed frames return null. */
class BinanceEventParser @Inject constructor(private val json: Json) {

    fun parse(text: String): MarketEvent? = try {
        val root = json.parseToJsonElement(text).jsonObject
        val stream = root["stream"]?.jsonPrimitive?.content
        val data = root["data"]
        when {
            stream == null || data == null -> null
            stream.endsWith("@aggTrade") ->
                json.decodeFromJsonElement(AggTradeDto.serializer(), data).let {
                    MarketEvent.Trade(it.symbol, it.price.toDouble(), it.quantity.toDouble(), it.tradeTime, isBuy = !it.buyerIsMaker)
                }
            stream.endsWith("@miniTicker") ->
                json.decodeFromJsonElement(MiniTickerDto.serializer(), data).let {
                    MarketEvent.DayStats(it.symbol, it.openPrice.toDouble(), it.closePrice.toDouble())
                }
            else -> null
        }
    } catch (e: SerializationException) {
        null
    } catch (e: IllegalArgumentException) { // not an object, or a non-numeric price
        null
    }
}
