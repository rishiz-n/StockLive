package com.rishiz.stocklive.domain

import com.rishiz.stocklive.domain.model.WatchSymbol
import com.rishiz.stocklive.domain.model.WatchlistSnapshot
import com.rishiz.stocklive.domain.repository.MarketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.scan
import javax.inject.Inject

class ObserveWatchlistUseCase @Inject constructor(
    private val repository: MarketRepository,
){
    operator fun invoke(
        symbols: List<WatchSymbol>,
        frameMillis: Long = DEFAULT_FRAME_MILLIS,
    ): Flow<WatchlistSnapshot> =
        repository.observeMarket(symbols)
            .scan(WatchlistSnapshot.initial(symbols)) { snapshot, event -> snapshot.reduce(event) }
            .sample(frameMillis)

    companion object {
        const val DEFAULT_FRAME_MILLIS = 100L
    }
}