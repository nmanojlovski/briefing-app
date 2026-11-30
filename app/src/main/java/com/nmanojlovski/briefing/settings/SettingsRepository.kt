package com.nmanojlovski.briefing.settings

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

// ===================== Light / dark mode =====================
// Chosen with the small sun/moon button in the corner of the main menu, and saved on the phone.
// Until you tap it the app follows the phone (SYSTEM); after that it stays light or dark.

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private const val PREFS = "settings"
private const val KEY_THEME = "theme"

// Reads and saves app settings (for now only the theme). An interface so tests can use a fake.
interface SettingsRepository {
    fun loadThemeMode(): ThemeMode
    fun saveThemeMode(mode: ThemeMode)
}

@Singleton
class DefaultSettingsRepository @Inject constructor(@ApplicationContext private val context: Context) : SettingsRepository {
    override fun loadThemeMode(): ThemeMode {
        val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_THEME, null)
        return ThemeMode.entries.find { it.name == name } ?: ThemeMode.SYSTEM
    }

    override fun saveThemeMode(mode: ThemeMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, mode.name)
            .apply()
        applyThemeMode(mode)
    }

    // The app's own screens follow ThemeMode through BriefingTheme (see MainActivity).
    // Since Android 12 we can also tell Android itself which mode this app wants. Then the
    // briefing pages switch too (they use the CSS prefers-color-scheme), and Android remembers it.
    private fun applyThemeMode(mode: ThemeMode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(UiModeManager::class.java).setApplicationNightMode(
                when (mode) {
                    ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO // follow the phone's setting
                    ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
                    ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
                }
            )
        }
    }
}

// The theme for MainActivity.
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
