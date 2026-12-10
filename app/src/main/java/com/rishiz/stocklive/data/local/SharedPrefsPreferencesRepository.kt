package com.livewatchlist.data.local

import android.content.Context
import com.rishiz.stocklive.domain.model.AccentTheme
import com.rishiz.stocklive.domain.model.MotionMode
import com.rishiz.stocklive.domain.model.UiPreferences
import com.livewatchlist.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** Two tiny enum settings: SharedPreferences is plenty, and avoids another dependency. */
@Singleton
class SharedPrefsPreferencesRepository @Inject constructor(
    @ApplicationContext context: Context,
) : PreferencesRepository {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    private val state = MutableStateFlow(
        UiPreferences(
            accent = read(KEY_ACCENT, AccentTheme.ICE),
            motion = read(KEY_MOTION, MotionMode.CALM),
        ),
    )
    override val preferences: StateFlow<UiPreferences> = state.asStateFlow()

    override fun setAccent(accent: AccentTheme) {
        prefs.edit().putString(KEY_ACCENT, accent.name).apply()
        state.update { it.copy(accent = accent) }
    }

    override fun setMotion(motion: MotionMode) {
        prefs.edit().putString(KEY_MOTION, motion.name).apply()
        state.update { it.copy(motion = motion) }
    }

    private inline fun <reified E : Enum<E>> read(key: String, default: E): E =
        prefs.getString(key, null)
            ?.let { name -> runCatching { enumValueOf<E>(name) }.getOrNull() }
            ?: default

    private companion object {
        const val FILE = "ui_prefs"
        const val KEY_ACCENT = "accent"
        const val KEY_MOTION = "motion"
    }
}
