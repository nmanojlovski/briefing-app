package com.nmanojlovski.briefing

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// A guided tour through the real app, used to record a demo video (see scripts/record-demo.sh).
// It's not a normal test: it runs on purpose slowly, with pauses, so a viewer can follow along.
// The regular device tests skip it.
@RunWith(AndroidJUnit4::class)
class DemoTour {
    @get:Rule
    val compose = createEmptyComposeRule()

    private fun pause(millis: Long = 1_500) = Thread.sleep(millis)

    private fun ComposeTestRule.waitForText(text: String, substring: Boolean = false, timeoutMillis: Long = 20_000) =
        waitUntil(timeoutMillis) { onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty() }

    private fun tap(text: String) {
        compose.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun tapIcon(description: String) {
        compose.onNodeWithContentDescription(description).performClick()
    }

    private fun back() {
        tapIcon("Back")
        pause()
    }

    @Test
    fun tour() {
        // Allow notifications up front, so Android's permission dialog doesn't cover the app.
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            instrumentation.uiAutomation.grantRuntimePermission(
                instrumentation.targetContext.packageName,
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            // ----- Main menu: greeting, date and the sky for this time of day -----
            compose.waitForText("Briefings")
            pause(3_000)

            // ----- Briefings: the list, one briefing, the archive star -----
            compose.onNodeWithText("Briefings").performClick()
            compose.waitForText("Briefing – ", substring = true)
            pause(2_000)
            compose.onAllNodesWithText("Briefing – ", substring = true)[0].performClick()
            pause(4_000) // the page loads
            repeat(3) {
                compose.onRoot().performTouchInput { swipeUp() }
                pause(1_200)
            }
            compose.onRoot().performTouchInput { swipeDown() }
            pause()
            tapIcon("Archive")
            pause(2_000)
            back()
            tapIcon("Show only archived")
            pause(2_000)
            tapIcon("Show all briefings")
            pause()
            back()

            // ----- Budget: add money in and out, then look at the charts -----
            compose.onNodeWithText("Budget").performClick()
            pause(2_000)
            addEntry(deposit = true, amount = "45000", category = "Salary", note = "November salary")
            addEntry(deposit = false, amount = "12000", category = "Rent", note = "Flat")
            addEntry(deposit = false, amount = "4350", category = "Food", note = "Groceries")
            addEntry(deposit = false, amount = "1800", category = "Transport", note = "Fuel")
            addEntry(deposit = false, amount = "2500", category = "Fun", note = "Cinema and dinner")
            pause(2_500)
            val list = compose.onNode(hasScrollAction())
            list.performScrollToNode(hasText("LAST 6 MONTHS"))
            pause(2_500)
            list.performScrollToNode(hasText("Cinema and dinner"))
            pause(2_500)
            list.performScrollToNode(hasText("BALANCE"))
            pause()
            back()

            // ----- Spin the wheel -----
            compose.onNodeWithText("Spin the wheel").performClick()
            pause()
            listOf("Ana", "Marko", "Elena", "Nikola").forEach { name ->
                compose.onNodeWithText("Add a name").performTextInput(name)
                tapIcon("Add")
                pause(500)
            }
            Espresso.closeSoftKeyboard()
            pause()
            tap("SPIN")
            pause(6_000) // the wheel spins and slows down
            pause(2_000) // the winner
            compose.onNodeWithText("OK").performClick()
            pause()
            back()

            // ----- Dark mode -----
            tapIcon("Switch to dark mode")
            pause(3_000)
            compose.onNodeWithText("Budget").performClick()
            pause(3_000)
            back()
            compose.onNodeWithText("Briefings").performClick()
            pause(3_000)
            back()
            pause(2_000)
        }
    }

    // Taps + on the budget screen and fills in the form like a person would.
    private fun addEntry(deposit: Boolean, amount: String, category: String, note: String) {
        tapIcon("Add an entry")
        pause(800)
        if (deposit) {
            compose.onNodeWithText("+ Deposit").performClick()
            pause(500)
        }
        compose.onNodeWithText("Amount").performTextInput(amount)
        compose.onNodeWithText("Note (optional)").performTextInput(note)
        Espresso.closeSoftKeyboard()
        pause(500)
        tap(category)
        pause(700)
        tap("Save")
        pause(1_200)
    }
}
