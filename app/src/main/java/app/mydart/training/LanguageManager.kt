package app.mydart.training

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList

/** Sprachwahl der App. [System] folgt der Geräte-Sprache. */
enum class AppLanguage(val tag: String?) {
    System(null),
    German("de"),
    English("en"),
}

/**
 * Schaltet die App-Sprache zur Laufzeit um, ohne Daten anzufassen.
 *
 * Nutzt den System-Dienst für App-Sprachen (ab Android 13, wir verlangen 14).
 * Das System merkt sich die Wahl selbst und startet die Activity bei Änderung neu,
 * daher braucht 0.1.0 noch keinen eigenen Speicher. Siehe docs/UI_UX.md, "Profil und Einstellungen".
 */
object LanguageManager {

    fun current(context: Context): AppLanguage {
        val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
        if (locales.isEmpty) return AppLanguage.System
        val language = locales[0].language
        return AppLanguage.entries.firstOrNull { it.tag == language } ?: AppLanguage.System
    }

    fun set(context: Context, language: AppLanguage) {
        val locales = if (language.tag == null) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList.forLanguageTags(language.tag)
        }
        context.getSystemService(LocaleManager::class.java).applicationLocales = locales
    }
}
