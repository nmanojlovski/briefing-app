package com.nmanojlovski.briefing.di

import com.nmanojlovski.briefing.feature.briefing.BriefingRepository
import com.nmanojlovski.briefing.widget.WidgetUpdater
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// For classes Android creates itself (the background worker and the widget), Hilt can't fill
// in a constructor. They ask for what they need through this entry point instead:
// EntryPointAccessors.fromApplication(context, AppEntryPoint::class.java).briefingRepository()
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppEntryPoint {
    fun briefingRepository(): BriefingRepository
    fun widgetUpdater(): WidgetUpdater
}
