package com.nmanojlovski.briefing

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// The app's Application class (registered in AndroidManifest.xml). @HiltAndroidApp starts Hilt,
// which then creates the shared objects from di/AppModule.kt when they're first needed.
@HiltAndroidApp
class PersonalApp : Application()
