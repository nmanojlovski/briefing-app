package com.nmanojlovski.briefing.feature.budget

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

// The budget screens' only way to the stored entries. It's an interface so tests can use a fake;
// the real one keeps them in Room (connected in di/RepositoryModule.kt).
interface BudgetRepository {
    // All entries, newest first; sends a new list whenever something changes.
    val entries: Flow<List<BudgetEntry>>

    suspend fun load(id: Long): BudgetEntry?
    suspend fun save(entry: BudgetEntry)
    suspend fun delete(entry: BudgetEntry)
}

// Hilt passes in the DAO (see di/AppModule.kt). Keeping Room behind the interface means the
// ViewModel doesn't know or care how entries are stored.
@Singleton
class RoomBudgetRepository @Inject constructor(private val dao: BudgetDao) : BudgetRepository {
    override val entries: Flow<List<BudgetEntry>> = dao.all()

    override suspend fun load(id: Long): BudgetEntry? = dao.get(id)

    override suspend fun save(entry: BudgetEntry) = dao.save(entry)

    override suspend fun delete(entry: BudgetEntry) = dao.delete(entry)
}
