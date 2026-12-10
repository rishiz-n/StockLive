package com.livewatchlist.domain.repository

import com.rishiz.stocklive.domain.model.AccentTheme
import com.rishiz.stocklive.domain.model.MotionMode
import com.rishiz.stocklive.domain.model.UiPreferences
import kotlinx.coroutines.flow.StateFlow

interface PreferencesRepository {
    val preferences: StateFlow<UiPreferences>
    fun setAccent(accent: AccentTheme)
    fun setMotion(motion: MotionMode)
}
