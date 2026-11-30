package com.nmanojlovski.briefing.di

import android.content.Context
import androidx.room.Room
import com.nmanojlovski.briefing.feature.briefing.BASE_URL
import com.nmanojlovski.briefing.feature.briefing.BriefingApi
import com.nmanojlovski.briefing.feature.budget.BudgetDao
import com.nmanojlovski.briefing.feature.budget.BudgetDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

// ===================== Dependency injection =====================
// Hilt builds the app's shared objects here, once, and hands them to every class that lists them
// in its @Inject constructor. Classes we wrote ourselves (repositories) only need @Inject;
// this module is for things built with a builder, like Retrofit and Room.
@Module
@InstallIn(SingletonComponent::class) // lives as long as the app
object AppModule {
    @Provides
    @Singleton
    fun json(): Json = Json { ignoreUnknownKeys = true } // don't crash if index.json gains new fields

    @Provides
    @Singleton
    fun briefingApi(json: Json): BriefingApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(BriefingApi::class.java)

    // Opening a database is slow, so the whole app shares one.
    @Provides
    @Singleton
    fun budgetDatabase(@ApplicationContext context: Context): BudgetDatabase =
        Room.databaseBuilder(context, BudgetDatabase::class.java, "budget.db").build()

    @Provides
    fun budgetDao(database: BudgetDatabase): BudgetDao = database.dao()
}
