package com.nmanojlovski.briefing.settings

import org.junit.Assert.assertEquals
import org.junit.Test

// The sun/moon button: the chosen mode is shown right away and saved.
class SettingsViewModelTest {
    private class FakeSettingsRepository(var saved: ThemeMode = ThemeMode.SYSTEM) : SettingsRepository {
        override fun loadThemeMode(): ThemeMode = saved

        override fun saveThemeMode(mode: ThemeMode) {
            saved = mode
        }
    }

    @Test
    fun followsThePhoneUntilYouChoose() {
        assertEquals(ThemeMode.SYSTEM, SettingsViewModel(FakeSettingsRepository()).themeMode)
    }

    @Test
    fun startsWithTheSavedChoice() {
        assertEquals(ThemeMode.DARK, SettingsViewModel(FakeSettingsRepository(ThemeMode.DARK)).themeMode)
    }

    @Test
    fun switchingSavesTheChoice() {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)

        viewModel.setDarkMode(true)
        assertEquals(ThemeMode.DARK, viewModel.themeMode)
        assertEquals(ThemeMode.DARK, repository.saved)

        viewModel.setDarkMode(false)
        assertEquals(ThemeMode.LIGHT, viewModel.themeMode)
        assertEquals(ThemeMode.LIGHT, repository.saved)
    }
}
