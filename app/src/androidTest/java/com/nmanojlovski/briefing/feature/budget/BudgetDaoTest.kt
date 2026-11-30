package com.nmanojlovski.briefing.feature.budget

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// The real Room database, on a phone or emulator. "In memory" means it's thrown away after each
// test and never touches your real budget. Run: right-click the androidTest folder → Run.
@RunWith(AndroidJUnit4::class)
class BudgetDaoTest {
    private lateinit var database: BudgetDatabase
    private lateinit var dao: BudgetDao

    @Before
    fun openDatabase() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BudgetDatabase::class.java).build()
        dao = database.dao()
    }

    @After
    fun closeDatabase() = database.close()

    private fun entry(amount: Long, date: String, category: Category = Category.FOOD) =
        BudgetEntry(amount = amount, isDeposit = category.isIncome, category = category, note = "", date = date)

    @Test
    fun entriesComeBackNewestFirst() = runTest {
        dao.save(entry(100, "2026-11-01"))
        dao.save(entry(200, "2026-11-20"))
        dao.save(entry(300, "2026-10-31"))

        assertEquals(listOf("2026-11-20", "2026-11-01", "2026-10-31"), dao.all().first().map { it.date })
    }

    @Test
    fun theCategoryIsStoredAndReadBack() = runTest {
        dao.save(entry(45_000, "2026-11-01", Category.SALARY))

        val stored = dao.all().first().single()
        assertEquals(Category.SALARY, stored.category)
        assertEquals(true, stored.isDeposit)
    }

    @Test
    fun savingTheSameIdUpdatesInsteadOfAddingANewRow() = runTest {
        dao.save(entry(100, "2026-11-01"))
        val stored = dao.all().first().single()

        dao.save(stored.copy(amount = 999))

        assertEquals(1, dao.all().first().size)
        assertEquals(999L, dao.get(stored.id)?.amount)
    }

    @Test
    fun deleteRemovesTheRow() = runTest {
        dao.save(entry(100, "2026-11-01"))
        val stored = dao.all().first().single()

        dao.delete(stored)

        assertEquals(emptyList<BudgetEntry>(), dao.all().first())
        assertNull(dao.get(stored.id))
    }
}
