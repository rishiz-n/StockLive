package com.rishiz.stocklive.domain.repository

import com.rishiz.stocklive.domain.model.MarketEvent
import com.rishiz.stocklive.domain.model.WatchSymbol
import kotlinx.coroutines.flow.Flow

interface MarketRepository {
    /** Cold, never-ending stream of market events. Reconnection is the implementation's job. */
    fun observeMarket(symbols: List<WatchSymbol>): Flow<MarketEvent>
}
