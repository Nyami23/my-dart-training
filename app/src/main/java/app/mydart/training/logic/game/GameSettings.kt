package app.mydart.training.logic.game

/**
 * Regelkopie einer Einheit: die Einstellungen, mit denen tatsächlich gespielt wurde.
 *
 * Sie liegt in der Logik und nicht in den Daten, damit die Regelmodule ohne Datenbank testbar
 * bleiben; gespeichert wird sie eingebettet in der Einheit (docs/architecture.md).
 *
 * Bewusst feste Felder statt JSON: Room kann sie ohne zusätzliche Bibliothek lesen, und die
 * Werte bleiben auch dann verständlich, wenn der Übungskatalog im Code sich später ändert.
 * Seltene, übungseigene Einstellungen kommen nach [extras].
 */
data class GameSettings(
    /** Zielzahl, etwa 20 bei A2. Null, wenn die Übung kein einzelnes Ziel hat. */
    val target: Int? = null,
    /** Geplante Zahl Darts, etwa 99 bei A2. Null bei Übungen ohne feste Länge. */
    val plannedDarts: Int? = null,
    /** Geplante Zahl Aufnahmen, etwa 33 bei A5. */
    val plannedVisits: Int? = null,
    /** Startrest, etwa 3001 bei A6 oder 501 bei A11. */
    val startRest: Int? = null,
    /** Double Out oder Single Out, nur bei Übungen mit Checkout gesetzt. */
    val finishRule: String? = null,
    /** Zeitgrenze in Sekunden, etwa 900 bei B10. */
    val timeLimitSeconds: Int? = null,
    /** Platz für übungseigene Werte im Format `schluessel=wert;`. Leer, wenn nicht gebraucht. */
    val extras: String = "",
) {
    fun extra(key: String): String? = GameExtras.get(extras, key)

    fun withExtra(key: String, value: String): GameSettings = copy(extras = GameExtras.put(extras, key, value))

    fun withoutExtra(key: String): GameSettings = copy(extras = GameExtras.remove(extras, key))
}

/**
 * Winziges Schlüssel-Wert-Format für [GameSettings.extras]: `a=1;b=2;`.
 *
 * Bewusst kein JSON: Es spart eine Bibliothek, und die Werte sind immer kurze Zahlen oder Namen.
 * Semikolon und Gleichheitszeichen sind deshalb in Werten nicht erlaubt.
 */
object GameExtras {
    /** Schlüssel des Zufalls-Startwerts, gesetzt beim Start einer Einheit (docs/architecture.md). */
    const val SEED_KEY = "seed"

    /** Schlüssel des Umschalt-Modus bei B1, C2 und D1 (Around the Clock), Werte siehe unten. */
    const val ADVANCE_MODE_KEY = "advance"

    /** Heutiges Verhalten: Ziel wechselt erst mit der nächsten Aufnahme (docs/TRAINING_GAMES.md). */
    const val ADVANCE_PER_VISIT = "visit"

    /** Ziel wechselt sofort nach einem Treffer, auch innerhalb derselben Aufnahme. */
    const val ADVANCE_PER_HIT = "hit"

    fun get(extras: String, key: String): String? = extras.split(';')
        .firstOrNull { it.startsWith("$key=") }
        ?.substringAfter('=')

    fun put(extras: String, key: String, value: String): String {
        require(';' !in value && '=' !in value) { "Wert darf kein ; oder = enthalten: $value" }
        val others = extras.split(';').filter { it.isNotEmpty() && !it.startsWith("$key=") }
        return (others + "$key=$value").joinToString(";")
    }

    fun remove(extras: String, key: String): String =
        extras.split(';').filter { it.isNotEmpty() && !it.startsWith("$key=") }.joinToString(";")
}

/** Uhr für Spieldauer und Zeitspiele. Als Schnittstelle, damit Tests feste Zeiten vorgeben können. */
fun interface GameClock {
    fun nowMillis(): Long

    companion object {
        val System = GameClock { java.lang.System.currentTimeMillis() }
    }
}
