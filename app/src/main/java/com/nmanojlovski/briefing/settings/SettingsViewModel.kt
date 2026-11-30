package com.nmanojlovski.briefing.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// The light/dark choice for MainActivity. Changes are saved through the repository.
@HiltViewModel
class SettingsViewModel @Inject constructor(private val repository: SettingsRepository) : ViewModel() {
    var themeMode by mutableStateOf(repository.loadThemeMode())
        private set

    // The sun/moon button: light or dark from now on, instead of following the phone.
    fun setDarkMode(dark: Boolean) {
        themeMode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT
        repository.saveThemeMode(themeMode)
    }
}
