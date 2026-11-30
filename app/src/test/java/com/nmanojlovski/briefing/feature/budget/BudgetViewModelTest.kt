package com.nmanojlovski.briefing.feature.budget

import com.nmanojlovski.briefing.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.YearMonth

// The budget screen's ViewModel, with an in-memory repository instead of Room.
@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeBudgetRepository()
    // lazy: created inside each test, after MainDispatcherRule has set up Dispatchers.Main.
    private val viewModel by lazy { BudgetViewModel(repository) }

    private fun food(amount: Long, date: String, note: String = "") =
        BudgetEntry(amount = amount, isDeposit = false, category = Category.FOOD, note = note, date = date)

    @Test
    fun startsAtThisMonthAndCannotGoIntoTheFuture() {
        val now = YearMonth.now()
        assertEquals(now, viewModel.month)

        viewModel.nextMonth()
        assertEquals(now, viewModel.month)

        viewModel.previousMonth()
        viewModel.previousMonth()
        assertEquals(now.minusMonths(2), viewModel.month)

        viewModel.nextMonth()
        assertEquals(now.minusMonths(1), viewModel.month)
    }

    @Test
    fun savedEntriesShowUpNewestFirst() = runTest {
        // `entries` only follows the repository while someone is watching it, like the screen does.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.entries.collect {} }

        viewModel.save(food(1_250, "2026-11-20", "Groceries"))
        viewModel.save(food(300, "2026-11-28", "Bakery"))

        assertEquals(listOf("Bakery", "Groceries"), viewModel.entries.value.map { it.note })
    }

    @Test
    fun editingKeepsTheSameEntry() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.entries.collect {} }
        viewModel.save(food(1_250, "2026-11-20"))
        val saved = viewModel.entries.value.single()

        viewModel.save(saved.copy(amount = 1_500))

        assertEquals(1_500L, viewModel.load(saved.id)?.amount)
        assertEquals(1, viewModel.entries.value.size)
    }

    @Test
    fun deletingRemovesTheEntry() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.entries.collect {} }
        viewModel.save(food(1_250, "2026-11-20"))
        val saved = viewModel.entries.value.single()

        viewModel.delete(saved)

        assertEquals(emptyList<BudgetEntry>(), viewModel.entries.value)
        assertNull(viewModel.load(saved.id))
    }
}
