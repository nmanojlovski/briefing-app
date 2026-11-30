package com.nmanojlovski.briefing.feature.budget

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nmanojlovski.briefing.ui.theme.PersonalAppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

// The budget screens as you'd use them: the test finds things by their text and taps them.
// They run on a phone or emulator, with an in-memory database behind a real ViewModel.
@RunWith(AndroidJUnit4::class)
class BudgetScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var database: BudgetDatabase
    private lateinit var viewModel: BudgetViewModel

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BudgetDatabase::class.java).build()
        viewModel = BudgetViewModel(RoomBudgetRepository(database.dao()))
    }

    @After
    fun tearDown() = database.close()

    private fun storedEntries() = runBlocking { database.dao().all().first() }

    @Test
    fun anEmptyMonthTellsYouHowToStart() {
        compose.setContent { PersonalAppTheme { BudgetScreen(viewModel, onAdd = {}, onEdit = {}, onBack = {}) } }

        compose.onNodeWithText("Nothing spent this month.").assertExists()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Tap + to add one", substring = true))
    }

    @Test
    fun aSavedEntryAppearsInTheList() {
        runBlocking {
            database.dao().save(
                BudgetEntry(
                    amount = 1_250,
                    isDeposit = false,
                    category = Category.FOOD,
                    note = "Groceries",
                    date = LocalDate.now().toString()
                )
            )
        }
        compose.setContent { PersonalAppTheme { BudgetScreen(viewModel, onAdd = {}, onEdit = {}, onBack = {}) } }

        // The list is long (balance, charts, entries), so scroll down to the entry first.
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Groceries"))
        compose.onNodeWithText("Groceries").assertExists()
        compose.onNodeWithText("−1,250 MKD").assertExists()
    }

    @Test
    fun fillingInTheFormSavesAnEntry() {
        var done = false
        compose.setContent { PersonalAppTheme { BudgetEntryScreen(viewModel, entryId = 0, onDone = { done = true }) } }

        compose.onNodeWithText("Amount").performTextInput("450")
        compose.onNodeWithText("Transport").performScrollTo().performClick()
        compose.onNodeWithText("Save").performScrollTo().performClick()

        compose.waitUntil(timeoutMillis = 5_000) { storedEntries().isNotEmpty() }
        val saved = storedEntries().single()
        assertEquals(450L, saved.amount)
        assertEquals(Category.TRANSPORT, saved.category)
        assertEquals(false, saved.isDeposit)
        assertTrue(done)
    }
}
