package com.nmanojlovski.briefing.feature.wheel

import org.junit.Assert.assertEquals
import org.junit.Test

// Adding and removing names on the wheel, with a fake that keeps them in memory.
class WheelViewModelTest {
    private class FakeWheelRepository(var saved: List<String> = emptyList()) : WheelRepository {
        override fun loadNames(): List<String> = saved

        override fun saveNames(names: List<String>) {
            saved = names.toList() // a copy, like writing it to storage
        }
    }

    @Test
    fun startsWithTheSavedNames() {
        val viewModel = WheelViewModel(FakeWheelRepository(listOf("Ana", "Marko")))
        assertEquals(listOf("Ana", "Marko"), viewModel.names.toList())
    }

    @Test
    fun addingAndRemovingNamesSavesThem() {
        val repository = FakeWheelRepository()
        val viewModel = WheelViewModel(repository)

        viewModel.add("Ana")
        viewModel.add("Marko")
        viewModel.removeAt(0)

        assertEquals(listOf("Marko"), viewModel.names.toList())
        assertEquals(listOf("Marko"), repository.saved)
    }

    @Test
    fun noMoreThanTheMaximum() {
        val viewModel = WheelViewModel(FakeWheelRepository())

        repeat(MAX_NAMES + 5) { viewModel.add("Name $it") }

        assertEquals(MAX_NAMES, viewModel.names.size)
    }
}
