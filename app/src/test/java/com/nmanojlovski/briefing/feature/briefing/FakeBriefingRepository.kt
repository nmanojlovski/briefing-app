package com.nmanojlovski.briefing.feature.briefing

import com.nmanojlovski.briefing.widget.WidgetUpdater
import java.io.IOException

// A pretend repository for tests: no internet, no files. A test sets what it should return
// (or that downloads should fail) and checks afterwards what the ViewModel asked it to do.
class FakeBriefingRepository : BriefingRepository {
    var index: List<BriefingEntry> = emptyList()
    var savedIndex: IndexState.Loaded? = null
    var failDownloads = false
    var archivedFiles: Set<String> = emptySet()
    val loadedPages = mutableListOf<String>()
    var cleanUps = 0

    override suspend fun fetchIndex(): List<BriefingEntry> {
        if (failDownloads) throw IOException("no internet")
        return index
    }

    override suspend fun loadSavedIndex(): IndexState.Loaded? = savedIndex

    override suspend fun loadPage(url: String): String? {
        loadedPages += url
        return "<html>$url</html>"
    }

    override fun loadArchived(): Set<String> = archivedFiles

    override fun saveArchived(files: Set<String>) {
        archivedFiles = files
    }

    override suspend fun cleanUpOldBriefings() {
        cleanUps++
    }
}

class FakeWidgetUpdater : WidgetUpdater {
    var updates = 0

    override suspend fun update() {
        updates++
    }
}
