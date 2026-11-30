package com.nmanojlovski.briefing.feature.wheel

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val PREFS = "wheel"
private const val KEY_NAMES = "names"

// Where the wheel's names are kept. An interface so tests can use a fake.
interface WheelRepository {
    fun loadNames(): List<String>
    fun saveNames(names: List<String>)
}

// Saves the names in SharedPreferences: a small key-value store on the phone,
// good for a few settings or a short list.
@Singleton
class SharedPrefsWheelRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) : WheelRepository {
    override fun loadNames(): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_NAMES, null)
            ?.split("\n")
            ?.filter { it.isNotBlank() }
            ?: emptyList()

    override fun saveNames(names: List<String>) {
        // edit { }: change the values inside the braces, then save them in the background.
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            putString(KEY_NAMES, names.joinToString("\n")) // names can't contain a line break (single-line field)
        }
    }
}
