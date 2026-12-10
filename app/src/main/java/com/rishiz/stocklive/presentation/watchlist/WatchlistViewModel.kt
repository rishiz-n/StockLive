package com.rishiz.stocklive.presentation.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rishiz.stocklive.di.DefaultDispatcher
import com.rishiz.stocklive.domain.model.AccentTheme
import com.rishiz.stocklive.domain.model.MotionMode
import com.rishiz.stocklive.domain.model.UiPreferences
import com.livewatchlist.domain.repository.PreferencesRepository
import com.rishiz.stocklive.domain.ObserveWatchlistUseCase
import com.rishiz.stocklive.domain.model.DefaultWatchlist
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    observeWatchlist: ObserveWatchlistUseCase,
    private val preferencesRepository: PreferencesRepository,
    @DefaultDispatcher dispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val selectedSymbol = MutableStateFlow(DefaultWatchlist.symbols.first().base)
    private val mapper = WatchlistUiMapper()

    val uiState: StateFlow<WatchlistUiState> = combine(
        observeWatchlist(DefaultWatchlist.symbols),
        selectedSymbol,
    ) { snapshot, symbol ->
        // Mapping is idempotent for an unchanged snapshot, so re-running it on a focus
        // change only swaps the hero; it never creates a phantom tick.
        mapper.map(snapshot, symbol, System.currentTimeMillis()).toUiState()
    }
        .flowOn(dispatcher) // formatting + mapping off the main thread
        .stateIn(
            scope = viewModelScope,
            // Survives rotation (5s grace) but closes the socket when the app is backgrounded.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WatchlistUiState(),
        )

    val preferences: StateFlow<UiPreferences> = preferencesRepository.preferences

    fun onSymbolSelected(symbol: String) {
        selectedSymbol.value = symbol
    }

    fun onAccentSelected(accent: AccentTheme) = preferencesRepository.setAccent(accent)

    fun onMotionSelected(motion: MotionMode) = preferencesRepository.setMotion(motion)
}
