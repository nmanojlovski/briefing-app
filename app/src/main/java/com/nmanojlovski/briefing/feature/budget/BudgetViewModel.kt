package com.nmanojlovski.briefing.feature.budget

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

// Shared by the budget screen and the add/edit screen.
@HiltViewModel
class BudgetViewModel @Inject constructor(private val repository: BudgetRepository) : ViewModel() {
    // All entries, newest first. stateIn turns the database Flow into a value screens can read.
    val entries: StateFlow<List<BudgetEntry>> =
        repository.entries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // The month the budget screen shows; the ‹ › arrows change it.
    var month by mutableStateOf(YearMonth.now())
        private set

    fun previousMonth() {
        month = month.minusMonths(1)
    }

    fun nextMonth() {
        if (month < YearMonth.now()) month = month.plusMonths(1)
    }

    suspend fun load(id: Long): BudgetEntry? = repository.load(id)

    fun save(entry: BudgetEntry) {
        viewModelScope.launch { repository.save(entry) }
    }

    fun delete(entry: BudgetEntry) {
        viewModelScope.launch { repository.delete(entry) }
    }
}
