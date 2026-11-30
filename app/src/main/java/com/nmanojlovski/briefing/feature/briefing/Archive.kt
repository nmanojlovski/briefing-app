package com.nmanojlovski.briefing.feature.briefing

import java.time.LocalDate

// ===================== Archive =====================
// Saved briefings (the .html files in filesDir) are deleted after KEEP_DAYS days,
// unless you archived them with the ★ button. Archived ones stay until you uninstall
// the app or tap "Clear storage" in its Android settings.
// The rules live here; BriefingRepository does the saving and deleting.

const val KEEP_DAYS = 10L

// The name a briefing is saved under, e.g. ".../briefings/2026-11-26.html" -> "2026-11-26.html".
fun briefingFileName(url: String): String = url.substringAfterLast('/')

// True for a saved briefing ("YYYY-MM-DD.html") more than KEEP_DAYS days old that isn't archived.
// Kept separate so it can be unit-tested without a phone.
fun shouldDelete(fileName: String, archived: Set<String>, today: LocalDate): Boolean {
    if (!fileName.endsWith(".html") || fileName in archived) return false
    val date = runCatching { LocalDate.parse(fileName.removeSuffix(".html")) }.getOrNull() ?: return false
    return date.isBefore(today.minusDays(KEEP_DAYS))
}
