package com.rishiz.stocklive.data.repository

import com.rishiz.stocklive.data.remote.binance.BinanceEventParser
import com.rishiz.stocklive.data.remote.binance.BinanceStreams
import com.rishiz.stocklive.data.remote.websocket.SocketFrame
import com.rishiz.stocklive.data.remote.websocket.WebSocketDataSource
import com.rishiz.stocklive.di.DefaultDispatcher
import com.rishiz.stocklive.domain.model.ConnectionState
import com.rishiz.stocklive.domain.model.MarketEvent
import com.rishiz.stocklive.domain.model.WatchSymbol
import com.rishiz.stocklive.domain.repository.MarketRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.retryWhen
import java.io.IOException
import javax.inject.Inject

class BinanceMarketRepo @Inject constructor(
    private val socket: WebSocketDataSource,
    private val parser: BinanceEventParser,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
) : MarketRepository {

    override fun observeMarket(symbols: List<WatchSymbol>): Flow<MarketEvent> = flow {
        val url = BinanceStreams.combinedUrl(symbols)
        var consecutiveFailures = 0

        val session = flow {
            socket.connect(url).collect { frame ->
                when (frame) {
                    SocketFrame.Opened -> {
                        consecutiveFailures = 0
                        emit(MarketEvent.Connection(ConnectionState.CONNECTED))
                    }
                    is SocketFrame.Text -> parser.parse(frame.value)?.let { emit(it) }
                }
            }
            // Binance closes sockets after 24h; a clean close is just another reason to reconnect.
            throw IOException("Socket closed by server")
        }.retryWhen { _, _ ->
            consecutiveFailures++
            val state = if (consecutiveFailures >= OFFLINE_AFTER_FAILURES) {
                ConnectionState.OFFLINE
            } else {
                ConnectionState.RECONNECTING
            }
            emit(MarketEvent.Connection(state))
            delay(backoffMillis(consecutiveFailures))
            true // keep retrying for as long as someone is collecting
        }

        emit(MarketEvent.Connection(ConnectionState.CONNECTING))
        emitAll(session)
    }.flowOn(dispatcher) // JSON parsing never touches the main thread


    internal companion object {
        const val OFFLINE_AFTER_FAILURES = 3
        private const val BASE_BACKOFF_MILLIS = 1_000L
        private const val MAX_BACKOFF_MILLIS = 30_000L

        /** 1s, 2s, 4s, 8s, 16s, then capped at 30s. */
        fun backoffMillis(failures: Int): Long =
            (BASE_BACKOFF_MILLIS shl (failures - 1).coerceIn(0, 5)).coerceAtMost(MAX_BACKOFF_MILLIS)
    }
}