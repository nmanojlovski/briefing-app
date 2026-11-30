package com.nmanojlovski.briefing.feature.briefing

import kotlinx.serialization.Serializable
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Url
import java.time.LocalDateTime

const val BASE_URL = "https://nmanojlovski.github.io/daily-briefing/"

// One entry of index.json: {"date": "2026-11-25", "title": "...", "url": "briefings/2026-11-25.html", "headlines": [...]}
// @Serializable lets kotlinx.serialization turn that JSON into this class.
// `headlines` (the day's top 3 stories) was added later, so older entries don't have it: then it's empty.
@Serializable
data class BriefingEntry(
    val date: String,
    val title: String,
    val url: String,
    val headlines: List<String> = emptyList()
) {
    val fullUrl: String get() = BASE_URL + url
}

// Retrofit writes the networking code for this interface (it's created in di/AppModule.kt).
interface BriefingApi {
    // Downloads BASE_URL + "index.json" and decodes it into a list.
    @GET("index.json")
    suspend fun getIndex(): List<BriefingEntry>

    // Downloads any URL as raw text; used for the HTML of one briefing.
    @GET
    suspend fun getPage(@Url url: String): ResponseBody
}

// Everything a screen can be showing. `sealed` means these three are the only options,
// so `when (state)` in the UI must handle all of them.
sealed interface IndexState {
    data object Loading : IndexState

    // offline = true: there's no internet, so this is the list saved on the phone last time.
    data class Loaded(
        val entries: List<BriefingEntry>,
        val updatedAt: LocalDateTime,
        val offline: Boolean = false
    ) : IndexState

    data class Error(val message: String) : IndexState
}
