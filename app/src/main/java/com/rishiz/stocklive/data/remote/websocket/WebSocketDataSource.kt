package com.rishiz.stocklive.data.remote.websocket

import kotlinx.coroutines.flow.Flow

sealed interface SocketFrame{
    data object Opened:SocketFrame
    data class Text(val value:String):SocketFrame
}

interface  WebSocketDataSource {
    fun connect(url:String): Flow<SocketFrame>
}
