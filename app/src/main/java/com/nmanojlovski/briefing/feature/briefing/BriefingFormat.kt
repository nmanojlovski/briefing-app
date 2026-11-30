package com.nmanojlovski.briefing.feature.briefing

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ----- Dates (shown in English, like the rest of the app) -----

internal val WEEKDAY_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)   // Thursday, 26 November
internal val MONTH_YEAR = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)       // November 2026
internal val SHORT_MONTH = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)            // Nov
internal val UPDATED_FORMAT = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ENGLISH) // 26 Nov, 09:03

internal fun parseDate(isoDate: String): LocalDate? = runCatching { LocalDate.parse(isoDate) }.getOrNull()

// "Today", "Yesterday", or e.g. "Tuesday, 24 November".
internal fun friendlyDate(isoDate: String): String {
    val date = parseDate(isoDate) ?: return isoDate
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(WEEKDAY_DATE)
    }
}

internal fun countText(count: Int) = if (count == 1) "1 briefing" else "$count briefings"
