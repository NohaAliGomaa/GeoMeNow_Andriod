package com.noha.geomenow.data.session

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

object GeoMeNowLocale {
    /** Cold-start locale, applied before the first composition. */
    fun attachBaseContext(context: Context): Context =
        context.createConfigurationContext(
            localizedConfiguration(context, GeoMeNowSession(context).locale)
        )

    /**
     * Wraps [context] so resources resolve against [languageTag] while keeping the
     * original context chain intact.
     *
     * A bare `createConfigurationContext` result cannot be used here: it is a
     * `ContextImpl`, and `hiltViewModel()` walks the `ContextWrapper` chain of
     * `LocalContext` to find the hosting Activity. Wrapping preserves that walk.
     */
    fun localizedContext(context: Context, languageTag: String): Context {
        val configuration = localizedConfiguration(context, languageTag)
        val localizedResources = context.createConfigurationContext(configuration).resources
        return LocalizedContext(context, localizedResources)
    }

    fun set(context: Context, languageTag: String) {
        GeoMeNowSession(context).setLocale(languageTag)
    }

    private fun localizedConfiguration(context: Context, languageTag: String): Configuration {
        val locale = languageTag.toLocale()
        return Configuration(context.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    private fun String.toLocale(): Locale = Locale.forLanguageTag(this)

    private class LocalizedContext(
        base: Context,
        private val localizedResources: Resources
    ) : ContextWrapper(base) {
        override fun getResources(): Resources = localizedResources
    }
}
