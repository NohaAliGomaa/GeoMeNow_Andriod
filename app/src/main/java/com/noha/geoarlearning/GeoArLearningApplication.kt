package com.noha.geoarlearning

import android.app.Application
import com.noha.geoarlearning.data.di.AppContainer
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry.
 *
 * - Hilt graph powers GeoMeNow Clean Architecture (`com.noha.geomenow.*`)
 * - [container] remains for the isolated legacy GPS/AR restaurant demo only
 */
@HiltAndroidApp
class GeoArLearningApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
