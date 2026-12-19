package app.mydart.training.logic

/**
 * Bevorzugte Doppelfelder (docs/UI_UX.md, "Profil und Einstellungen").
 *
 * Ein Doppel wird als Zahl gespeichert: 1 bis 20 für D1 bis D20, [BULL] für das Bullseye.
 * Das Bullseye zählt als Doppel (docs/REQUIREMENTS.md, "Matches am selben Gerät").
 */
object PreferredDoubles {
    const val BULL = 25

    /** Alle wählbaren Doppel in der Reihenfolge der Anzeige. */
    val all: List<Int> = (1..20).toList() + BULL

    /** Speicherform in der Datenbank, z. B. "8,16,25". Sortiert, damit gleiche Auswahl gleich gespeichert wird. */
    fun encode(doubles: Set<Int>): String =
        doubles.filter { it in all }.sorted().joinToString(",")

    /** Unbekannte oder defekte Einträge werden verworfen, statt die App abstürzen zu lassen. */
    fun decode(stored: String): Set<Int> =
        stored.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in all }.toSet()
}
