package com.rishiz.stocklive

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rishiz.stocklive.presentation.theme.WatchlistTheme
import com.rishiz.stocklive.presentation.watchlist.WatchlistScreen
import com.rishiz.stocklive.presentation.watchlist.WatchlistViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: WatchlistViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            WatchlistTheme(accent = preferences.accent, motion = preferences.motion) {
                // Lifecycle-aware: collection (and the socket, via WhileSubscribed) stops in the background.
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                WatchlistScreen(
                    state = state,
                    preferences = preferences,
                    onSymbolSelected = viewModel::onSymbolSelected,
                    onAccentSelected = viewModel::onAccentSelected,
                    onMotionSelected = viewModel::onMotionSelected,
                )
            }
        }
    }
}