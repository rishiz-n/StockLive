package com.rishiz.stocklive.data.remote.websocket

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject

class OkHttpWebSocketDs @Inject constructor(
    private val client: OkHttpClient
):WebSocketDataSource {
    private companion object {
        const val NORMAL_CLOSURE = 1000
    }

    override fun connect(url: String): Flow<SocketFrame> = callbackFlow {
        val listener = object:WebSocketListener(){
            override fun onOpen(webSocket: WebSocket, response: Response) {
                trySend(SocketFrame.Opened)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                trySend(SocketFrame.Text(text))
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(NORMAL_CLOSURE, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                channel.close()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                channel.close(t)
            }

        }

        val socket = client.newWebSocket(Request.Builder().url(url).build(), listener)
        awaitClose { socket.close(NORMAL_CLOSURE, null) }
    }
        // Bounded and never blocks OkHttp's reader thread. If the consumer ever falls behind,
        // the oldest frames go first: for prices, the newest value is the one that matters.
        .buffer(capacity = 256, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    }
