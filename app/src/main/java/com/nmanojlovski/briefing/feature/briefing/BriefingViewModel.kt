package com.nmanojlovski.briefing.feature.briefing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nmanojlovski.briefing.widget.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

// Holds the list of briefings and the archive for the briefing screens. It survives screen
// rotation, and all screens read the same `state`.
// @HiltViewModel: Hilt builds it and hands in the repository and widget updater.
@HiltViewModel
class BriefingViewModel @Inject constructor(
    private val repository: BriefingRepository,
    private val widgets: WidgetUpdater
) : ViewModel() {
    var state by mutableStateOf<IndexState>(IndexState.Loading)
        private set

    // True while a pull-to-refresh is running (shows the spinner above the list).
    var isRefreshing by mutableStateOf(false)
        private set

    // File names of the archived briefings, e.g. "2026-11-26.html" (see Archive.kt).
    var archived by mutableStateOf(repository.loadArchived())
        private set

    init {
        // Once per app start: delete saved briefings older than KEEP_DAYS days, unless archived.
        viewModelScope.launch { repository.cleanUpOldBriefings() }
    }

    // The ★ button: archive a briefing (keep it on the phone for good), or take it out again.
    fun toggleArchive(url: String) {
        val file = briefingFileName(url)
        archived = if (file in archived) archived - file else archived + file
        repository.saveArchived(archived)
        // Make sure an archived briefing really is saved on the phone.
        if (file in archived) viewModelScope.launch { repository.loadPage(url) }
    }

    // The page for the reader: downloaded (and saved), or the saved copy when offline.
    suspend fun loadPage(url: String): String? = repository.loadPage(url)

    fun refresh() {
        // launch starts a coroutine: the download waits for the network without freezing the screen.
        viewModelScope.launch {
            if (state is IndexState.Loaded) isRefreshing = true else state = IndexState.Loading
            try {
                val entries = repository.fetchIndex()
                state = IndexState.Loaded(entries, updatedAt = LocalDateTime.now())
                widgets.update() // show the newest headlines on the home screen too
            } catch (e: Exception) {
                // No internet, server error or broken JSON.
                // Keep a list we already show (marked offline), or fall back to the saved one.
                val current = state
                state = if (current is IndexState.Loaded) {
                    current.copy(offline = true)
                } else {
                    repository.loadSavedIndex()
                        ?: IndexState.Error("Couldn't load the briefings.\nCheck your internet connection.")
                }
            } finally {
                isRefreshing = false
            }
        }
    }
}
