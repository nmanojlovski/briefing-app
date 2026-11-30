package com.nmanojlovski.briefing.di

import com.nmanojlovski.briefing.feature.briefing.BriefingRepository
import com.nmanojlovski.briefing.feature.briefing.DefaultBriefingRepository
import com.nmanojlovski.briefing.feature.budget.BudgetRepository
import com.nmanojlovski.briefing.feature.budget.RoomBudgetRepository
import com.nmanojlovski.briefing.feature.wheel.SharedPrefsWheelRepository
import com.nmanojlovski.briefing.feature.wheel.WheelRepository
import com.nmanojlovski.briefing.settings.DefaultSettingsRepository
import com.nmanojlovski.briefing.settings.SettingsRepository
import com.nmanojlovski.briefing.widget.GlanceWidgetUpdater
import com.nmanojlovski.briefing.widget.WidgetUpdater
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Tells Hilt which real class to use when someone asks for an interface. For example, a ViewModel
// asks for a BriefingRepository and gets the DefaultBriefingRepository. Tests skip Hilt and pass
// fakes into the ViewModels directly.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun briefingRepository(impl: DefaultBriefingRepository): BriefingRepository

    @Binds
    abstract fun budgetRepository(impl: RoomBudgetRepository): BudgetRepository

    @Binds
    abstract fun wheelRepository(impl: SharedPrefsWheelRepository): WheelRepository

    @Binds
    abstract fun settingsRepository(impl: DefaultSettingsRepository): SettingsRepository

    @Binds
    abstract fun widgetUpdater(impl: GlanceWidgetUpdater): WidgetUpdater
}
