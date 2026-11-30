package com.nmanojlovski.briefing.feature.briefing

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

private const val INDEX_FILE = "index.json"
private const val ARCHIVE_PREFS = "archive"
private const val KEY_ARCHIVED_FILES = "files"

// The one place that knows where briefings come from and where they're kept.
// ViewModels, the background check and the widget all go through it instead of touching
// files or the network themselves.
// It's an interface so tests can swap in a fake (see FakeBriefingRepository in the tests);
// the real one is DefaultBriefingRepository below, connected in di/RepositoryModule.kt.
interface BriefingRepository {
    // Downloads index.json, keeps a copy on the phone and returns the briefings, newest first.
    suspend fun fetchIndex(): List<BriefingEntry>

    // The list saved by fetchIndex, or null if there is none yet.
    suspend fun loadSavedIndex(): IndexState.Loaded?

    // Downloads one briefing page and keeps a copy. Without internet it returns the saved copy,
    // or null if this briefing was never opened before.
    suspend fun loadPage(url: String): String?

    // The file names of all archived briefings, and saving them (see Archive.kt for the rules).
    fun loadArchived(): Set<String>
    fun saveArchived(files: Set<String>)

    // Deletes old saved briefings that aren't archived.
    suspend fun cleanUpOldBriefings()
}

// The real repository: the website (through BriefingApi), saved copies in the app's private
// storage (filesDir) and the archive list (SharedPreferences).
// @Singleton + @Inject constructor: Hilt creates one for the whole app.
@Singleton
class DefaultBriefingRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val api: BriefingApi,
    private val json: Json
) : BriefingRepository {
    override suspend fun fetchIndex(): List<BriefingEntry> {
        val entries = api.getIndex().sortedByDescending { it.date } // newest first
        saveFile(INDEX_FILE, json.encodeToString(SavedIndex.serializer(), SavedIndex(LocalDateTime.now().toString(), entries)))
        return entries
    }

    override suspend fun loadSavedIndex(): IndexState.Loaded? {
        val text = readFile(INDEX_FILE) ?: return null
        return runCatching {
            val saved = json.decodeFromString(SavedIndex.serializer(), text)
            IndexState.Loaded(saved.entries, LocalDateTime.parse(saved.updatedAt), offline = true)
        }.getOrNull()
    }

    override suspend fun loadPage(url: String): String? {
        val fileName = briefingFileName(url) // e.g. "2026-11-25.html"
        return try {
            val html = api.getPage(url).string()
            saveFile(fileName, html)
            html
        } catch (e: Exception) {
            readFile(fileName)
        }
    }

    // ----- Archive -----

    override fun loadArchived(): Set<String> =
        context.getSharedPreferences(ARCHIVE_PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_ARCHIVED_FILES, null)
            ?.toSet() // a copy: Android doesn't allow changing the set it returns
            ?: emptySet()

    override fun saveArchived(files: Set<String>) {
        // edit { }: change the values inside the braces, then save them in the background.
        context.getSharedPreferences(ARCHIVE_PREFS, Context.MODE_PRIVATE).edit {
            putStringSet(KEY_ARCHIVED_FILES, files)
        }
    }

    // index.json and other files are left alone.
    override suspend fun cleanUpOldBriefings() {
        withContext(Dispatchers.IO) { // file work happens on a background thread
            val archived = loadArchived()
            val today = LocalDate.now()
            context.filesDir.listFiles()?.forEach { file ->
                if (shouldDelete(file.name, archived, today)) file.delete()
            }
        }
    }

    // ----- Files in the app's private storage -----
    // Only this app can read them, and they stay until the app is uninstalled.

    // Dispatchers.IO: file reading and writing happen on a background thread, not the UI thread.
    private suspend fun saveFile(name: String, text: String) = withContext(Dispatchers.IO) {
        runCatching { File(context.filesDir, name).writeText(text) }
    }

    private suspend fun readFile(name: String): String? = withContext(Dispatchers.IO) {
        runCatching { File(context.filesDir, name).readText() }.getOrNull() // null if the file doesn't exist
    }
}

// The list as it's saved on the phone, together with when it was downloaded.
@Serializable
private data class SavedIndex(val updatedAt: String, val entries: List<BriefingEntry>)
