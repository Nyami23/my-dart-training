package app.mydart.training

import androidx.annotation.StringRes

/**
 * Die fünf festen Bereiche der unteren Navigation (docs/UI_UX.md, "Navigation").
 *
 * Reihenfolge und [id] sind Teil des Vertrags: Die Reihenfolge bestimmt die Anzeige,
 * die [id] bleibt stabil, falls Bereiche später gespeichert oder verlinkt werden.
 * Symbole stehen bewusst nicht hier, damit die Klasse ohne Compose testbar bleibt.
 */
enum class AppSection(val id: String, @param:StringRes val titleRes: Int) {
    Start("start", R.string.nav_start),
    Training("training", R.string.nav_training),
    Match("match", R.string.nav_match),
    Statistics("statistics", R.string.nav_statistics),
    Profile("profile", R.string.nav_profile),
}
