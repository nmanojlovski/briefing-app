package com.nmanojlovski.briefing.feature.budget

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

// The budget screens' only way to the database. Hilt passes in the DAO (see di/AppModule.kt).
// Keeping Room behind this class means the ViewModel doesn't know or care how entries are stored.
@Singleton
class BudgetRepository @Inject constructor(private val dao: BudgetDao) {
    // All entries, newest first; sends a new list whenever something changes.
    val entries: Flow<List<BudgetEntry>> = dao.all()

    suspend fun load(id: Long): BudgetEntry? = dao.get(id)

    suspend fun save(entry: BudgetEntry) = dao.save(entry)

    suspend fun delete(entry: BudgetEntry) = dao.delete(entry)
}
