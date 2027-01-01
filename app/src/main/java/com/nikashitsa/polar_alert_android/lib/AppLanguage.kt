package com.nikashitsa.polar_alert_android.lib

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

enum class AppLanguage(val tag: String, val code: String, val displayName: String) {
    EN("en", "EN", "English"),
    ES("es", "ES", "Español");

    companion object {
        val DEFAULT = EN

        fun fromTag(tag: String?): AppLanguage? = entries.firstOrNull { it.tag == tag }

        fun fromLocale(locale: Locale): AppLanguage? = fromTag(locale.language)

        /**
         * The language the UI is in: the user's pick, else the first device language we have
         * a translation for, else English. Mirrors how Android resolves resources when no
         * override is applied, so the button always names the language actually shown.
         */
        fun resolve(savedTag: String?): AppLanguage {
            fromTag(savedTag)?.let { return it }
            // The system configuration, not Locale.getDefault(), which the app can change.
            val deviceLocales = Resources.getSystem().configuration.locales
            for (i in 0 until deviceLocales.size()) {
                fromLocale(deviceLocales[i])?.let { return it }
            }
            return DEFAULT
        }
    }
}

/**
 * Reads the saved language tag synchronously. Only for `attachBaseContext`, which has to
 * decide the locale before the Activity exists; the read is a single small file.
 */
fun readSavedLanguageBlocking(context: Context): String? = runCatching {
    runBlocking { context.applicationContext.dataStore.data.first()[SettingsKeys.language] }
}.getOrNull()

/**
 * A copy of this context whose resources use [tag]'s locale. A null or unknown tag leaves the
 * context untouched, so Android picks the best match from the device languages as usual.
 */
fun Context.withLanguage(tag: String?): Context {
    val language = AppLanguage.fromTag(tag) ?: return this
    val config = Configuration(resources.configuration)
    config.setLocales(LocaleList(Locale.forLanguageTag(language.tag)))
    return createConfigurationContext(config)
}
