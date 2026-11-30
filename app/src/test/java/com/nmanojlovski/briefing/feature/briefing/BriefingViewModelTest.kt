package com.nmanojlovski.briefing.feature.briefing

import com.nmanojlovski.briefing.util.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

// The briefing list and archive, with a fake repository instead of the internet and files.
class BriefingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeBriefingRepository()
    private val widgets = FakeWidgetUpdater()
    private val today = BriefingEntry("2026-11-30", "Briefing – 30 Nov 2026", "briefings/2026-11-30.html")
    private val yesterday = BriefingEntry("2026-11-29", "Briefing – 29 Nov 2026", "briefings/2026-11-29.html")

    private fun viewModel() = BriefingViewModel(repository, widgets)

    @Test
    fun cleansUpOldBriefingsWhenCreated() {
        viewModel()
        assertEquals(1, repository.cleanUps)
    }

    @Test
    fun refreshShowsTheDownloadedListAndUpdatesTheWidget() {
        repository.index = listOf(today, yesterday)
        val vm = viewModel()

        vm.refresh()

        val state = vm.state as IndexState.Loaded
        assertEquals(listOf(today, yesterday), state.entries)
        assertFalse(state.offline)
        assertFalse(vm.isRefreshing)
        assertEquals(1, widgets.updates)
    }

    @Test
    fun withoutInternetItShowsTheSavedList() {
        val saved = IndexState.Loaded(listOf(yesterday), LocalDateTime.of(2026, 11, 29, 9, 5), offline = true)
        repository.failDownloads = true
        repository.savedIndex = saved
        val vm = viewModel()

        vm.refresh()

        assertEquals(saved, vm.state)
        assertEquals(0, widgets.updates)
    }

    @Test
    fun withoutInternetAndNothingSavedItShowsAnError() {
        repository.failDownloads = true
        val vm = viewModel()

        vm.refresh()

        assertTrue(vm.state is IndexState.Error)
    }

    @Test
    fun losingInternetKeepsTheListButMarksItOffline() {
        repository.index = listOf(today)
        val vm = viewModel()
        vm.refresh()

        repository.failDownloads = true
        vm.refresh()

        val state = vm.state as IndexState.Loaded
        assertEquals(listOf(today), state.entries)
        assertTrue(state.offline)
    }

    @Test
    fun archiveIsReadAtStart() {
        repository.archivedFiles = setOf("2026-11-01.html")
        assertEquals(setOf("2026-11-01.html"), viewModel().archived)
    }

    @Test
    fun archivingSavesTheChoiceAndMakesSureThePageIsSaved() {
        val vm = viewModel()

        vm.toggleArchive(today.fullUrl)

        assertEquals(setOf("2026-11-30.html"), vm.archived)
        assertEquals(setOf("2026-11-30.html"), repository.archivedFiles)
        assertEquals(listOf(today.fullUrl), repository.loadedPages)
    }

    @Test
    fun archivingAgainTakesItOut() {
        val vm = viewModel()
        vm.toggleArchive(today.fullUrl)

        vm.toggleArchive(today.fullUrl)

        assertEquals(emptySet<String>(), vm.archived)
        assertEquals(emptySet<String>(), repository.archivedFiles)
        assertEquals(1, repository.loadedPages.size) // no download when taking it out
    }
}
