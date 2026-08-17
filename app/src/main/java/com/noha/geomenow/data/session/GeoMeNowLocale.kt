package com.noha.geomenow.data.session

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object GeoMeNowLocale {
    fun attachBaseContext(context: Context): Context {
        val locale = GeoMeNowSession(context).locale.toLocale()
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }

    fun set(context: Context, languageTag: String) {
        GeoMeNowSession(context).setLocale(languageTag)
    }

    private fun String.toLocale(): Locale = Locale.forLanguageTag(this)
}
