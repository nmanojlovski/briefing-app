package com.nmanojlovski.briefing.feature.wheel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// The names on the wheel for WheelScreen. Every change is saved through the repository.
@HiltViewModel
class WheelViewModel @Inject constructor(private val repository: WheelRepository) : ViewModel() {
    // mutableStateListOf: a list that redraws the screen whenever a name is added or removed.
    val names: SnapshotStateList<String> = mutableStateListOf<String>().apply { addAll(repository.loadNames()) }

    fun add(name: String) {
        if (names.size >= MAX_NAMES) return
        names.add(name)
        repository.saveNames(names)
    }

    fun removeAt(index: Int) {
        names.removeAt(index)
        repository.saveNames(names)
    }
}
