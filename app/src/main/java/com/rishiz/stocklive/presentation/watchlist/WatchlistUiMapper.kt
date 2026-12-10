package com.rishiz.stocklive.presentation.watchlist

import com.rishiz.stocklive.domain.model.ConnectionState
import com.rishiz.stocklive.domain.model.Quote
import com.rishiz.stocklive.domain.model.WatchlistSnapshot
import com.rishiz.stocklive.presentation.util.getDrawableIdForCoin
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class MappedWatchlist(
    val status: ConnectionStatus,
    val rows: List<StockUiModel>,
    val focus: FocusUiModel?,
    val tape: List<TradeUiModel>,
    val ticksPerSecond: Int,
) {
    fun toUiState(): WatchlistUiState = WatchlistUiState(
        status = status,
        isLoading = rows.isEmpty(),
        stocks = rows,
        focus = focus,
        selectedSymbol = focus?.stock?.symbol.orEmpty(),
        tape = tape,
        ticksPerSecond = ticksPerSecond,
    )
}

/**
 * Turns domain snapshots into render-ready state. Stateful on purpose: it remembers, per
 * symbol, the last published price (flash direction + tick id), the trend history and the
 * timestamped series behind the live chart. Must be called sequentially (it is, from one flow).
 */
class WatchlistUiMapper(
    private val historySize: Int = 40,
    private val windowMillis: Long = 45_000,
) {
    private class RowState(
        var lastPrice: Double,
        var tickId: Long,
        val history: ArrayDeque<Float>,
        var model: StockUiModel,
        val series: SeriesBuffer,
    )

    private val rows = HashMap<String, RowState>()
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    private var lastCount = -1L
    private var lastCountTime = 0L
    private var rate = 0.0

    fun map(snapshot: WatchlistSnapshot, focusedSymbol: String, nowMillis: Long): MappedWatchlist {
        val models = snapshot.quotes.mapNotNull { quote -> quote.price?.let { rowFor(quote, it, nowMillis) } }

        val focusModel = models.firstOrNull { it.symbol == focusedSymbol } ?: models.firstOrNull()
        val focus = focusModel?.let {
            val state = rows.getValue(it.symbol)
            FocusUiModel(it, PriceFormatter.tag(state.lastPrice), state.series.toSeries())
        }

        val bases = snapshot.quotes.associate { it.symbol.pair to it.symbol.base }
        val tape = snapshot.trades.take(TAPE_SIZE).map {
            TradeUiModel(
                id = it.id,
                symbol = bases[it.pair] ?: it.pair,
                price = PriceFormatter.plain(it.price),
                quantity = PriceFormatter.quantity(it.quantity),
                time = timeFormat.format(Date(it.timeMillis)),
                isBuy = it.isBuy,
            )
        }

        return MappedWatchlist(
            status = snapshot.connection.toUi(),
            rows = models,
            focus = focus,
            tape = tape,
            ticksPerSecond = ticksPerSecond(snapshot.tradeCount, nowMillis),
        )
    }

    private fun rowFor(quote: Quote, price: Double, now: Long): StockUiModel {
        val key = quote.symbol.base
        val change = quote.changePercent
        val existing = rows[key]

        if (existing == null) {
            val history = ArrayDeque<Float>().apply { addLast(price.toFloat()) }
            val series = SeriesBuffer().apply { add(now, price) }
            val model = build(quote, price, change, PriceDirection.NONE, 0L, "", history)
            rows[key] = RowState(price, 0L, history, model, series)
            return model
        }

        if (price == existing.lastPrice) {
            // Same price: keep direction + tickId so a running flash is not disturbed.
            // If the 24h open didn't change either, the copy is equal and the row skips.
            existing.model = existing.model.copy(
                changePercent = PriceFormatter.change(change),
                isDayPositive = (change ?: 0.0) >= 0.0,
            )
            return existing.model
        }

        val delta = price - existing.lastPrice
        val direction = if (delta > 0) PriceDirection.UP else PriceDirection.DOWN
        existing.lastPrice = price
        existing.tickId++
        existing.history.addLast(price.toFloat())
        if (existing.history.size > historySize) existing.history.removeFirst()
        existing.series.add(now, price)
        existing.series.trim(now - windowMillis)
        existing.model = build(
            quote, price, change, direction, existing.tickId, PriceFormatter.delta(delta), existing.history,
        )
        return existing.model
    }

    private fun build(
        quote: Quote,
        price: Double,
        change: Double?,
        direction: PriceDirection,
        tickId: Long,
        deltaText: String,
        history: ArrayDeque<Float>,
    ) = StockUiModel(
        symbol = quote.symbol.base,
        name = quote.symbol.name,
        iconRes = getDrawableIdForCoin(quote.symbol.base),
        quote = quote.symbol.quote,
        price = PriceFormatter.price(price),
        changePercent = PriceFormatter.change(change),
        isDayPositive = (change ?: 0.0) >= 0.0,
        direction = direction,
        tickId = tickId,
        deltaText = deltaText,
        sparkline = history.toList(),
    )

    /** Smoothed trades-per-second, measured over windows of at least 400 ms. */
    private fun ticksPerSecond(count: Long, now: Long): Int {
        if (lastCount < 0) {
            lastCount = count
            lastCountTime = now
            return 0
        }
        val dt = now - lastCountTime
        if (dt >= RATE_WINDOW_MS) {
            val instant = (count - lastCount) * 1_000.0 / dt
            rate = if (rate == 0.0) instant else rate * 0.7 + instant * 0.3
            lastCount = count
            lastCountTime = now
        }
        return rate.roundToInt()
    }

    private fun ConnectionState.toUi(): ConnectionStatus = when (this) {
        ConnectionState.CONNECTING -> ConnectionStatus.CONNECTING
        ConnectionState.CONNECTED -> ConnectionStatus.LIVE
        ConnectionState.RECONNECTING -> ConnectionStatus.RECONNECTING
        ConnectionState.OFFLINE -> ConnectionStatus.OFFLINE
    }

    /** Append-only time series with cheap trimming from the front; copied out for the chart. */
    private class SeriesBuffer {
        private var times = LongArray(512)
        private var prices = DoubleArray(512)
        private var head = 0
        private var count = 0

        fun add(time: Long, price: Double) {
            if (head + count == times.size) {
                if (head > 0) {
                    System.arraycopy(times, head, times, 0, count)
                    System.arraycopy(prices, head, prices, 0, count)
                    head = 0
                } else {
                    times = times.copyOf(times.size * 2)
                    prices = prices.copyOf(prices.size * 2)
                }
            }
            times[head + count] = time
            prices[head + count] = price
            count++
        }

        /** Drops points older than [minTime], always keeping the latest one. */
        fun trim(minTime: Long) {
            while (count > 1 && times[head] < minTime) {
                head++
                count--
            }
        }

        fun toSeries() = PriceSeries(
            times.copyOfRange(head, head + count),
            prices.copyOfRange(head, head + count),
        )
    }

    private companion object {
        const val TAPE_SIZE = 3
        const val RATE_WINDOW_MS = 400L
    }
}
