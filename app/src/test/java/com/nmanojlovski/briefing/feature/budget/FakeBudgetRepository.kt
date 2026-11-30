package com.nmanojlovski.briefing.feature.budget

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Keeps entries in memory instead of Room, and behaves like the real one:
// new entries get an id, saving an existing id replaces it, the list is newest first.
class FakeBudgetRepository : BudgetRepository {
    private val stored = MutableStateFlow<List<BudgetEntry>>(emptyList())
    private var nextId = 1L

    override val entries: StateFlow<List<BudgetEntry>> = stored

    override suspend fun load(id: Long): BudgetEntry? = stored.value.find { it.id == id }

    override suspend fun save(entry: BudgetEntry) {
        val withId = if (entry.id == 0L) entry.copy(id = nextId++) else entry
        stored.value = (stored.value.filter { it.id != withId.id } + withId)
            .sortedWith(compareByDescending<BudgetEntry> { it.date }.thenByDescending { it.id })
    }

    override suspend fun delete(entry: BudgetEntry) {
        stored.value = stored.value.filter { it.id != entry.id }
    }
}
