package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import app.mydart.training.logic.RejectReason
import kotlin.random.Random

/**
 * Wie der Spieler eine Aufnahme nachträglich erfasst (docs/TRAINING_GAMES.md).
 *
 * Die Eingabeart bestimmt die Tastatur im Spielbildschirm und auch, wie viel sich später
 * auswerten lässt: Aus einem reinen Gesamtscore entstehen keine Einzeldarts und damit keine
 * Feldstatistik (docs/ACCEPTANCE_TESTS.md, T17).
 */
enum class InputKind {
    /** Je Dart eine grobe Einordnung, etwa Treffer oder linker Nachbar (A2, C4, D3, E1, E4, E5). */
    CategoryPerDart,

    /** Eine Summe für die ganze Aufnahme (A5, A6, A11, A12, F1, F2, F3). */
    TotalScore,

    /** Nur die Zahl der Treffer in dieser Aufnahme (C1, C5, C7, C10, D7). */
    HitCount,

    /** Je Dart das genaue Feld (A10, B7, C9, D8, E6). */
    FieldPerDart,
}

/**
 * Grobe Einordnung eines Wurfs, wenn das genaue Feld nicht erfasst wird.
 *
 * Welche Werte eine Übung anbietet, legt das jeweilige Regelmodul fest. A2 nutzt Treffer,
 * beide Nachbarn und den sonstigen Fehlwurf (docs/TRAINING_GAMES.md, A2).
 */
enum class HitCategory {
    Hit,
    LeftNeighbour,
    RightNeighbour,
    /** Daneben, aber nicht in einem Nachbarsegment. */
    OtherMiss,
    /** Zu weit innen, etwa im großen Single statt im Doppel oder Triple (C4, D3). */
    InnerMiss,
    /** Zu weit außen, etwa im Draht oder daneben (C4); bei D3 das große Single hinter dem Triple. */
    OuterMiss,
    /** Nur bei D3: das Doppel getroffen statt des Triples, noch weiter außen als [OuterMiss]. */
    DoubleMiss,
    /** Das äußere Bull, 25 Punkte (E1, E5). */
    OuterBull,
    /** Das Bullseye, 50 Punkte (E1, E5). */
    Bullseye,
}

/** Die Eingabe für genau eine Aufnahme. Welche Form gilt, sagt [TrainingGame.inputKind]. */
sealed interface VisitInput {
    data class Categories(val values: List<HitCategory>) : VisitInput

    data class Total(val score: Int, val darts: Int) : VisitInput

    data class Hits(val count: Int, val darts: Int) : VisitInput

    /** Null an einer Stelle bedeutet: dieser Dart wurde nicht mehr geworfen. */
    data class Fields(val values: List<DartField?>) : VisitInput

    /**
     * Der Spieler meldet die Aufnahme ausdrücklich als Bust (X01-artige Übungen wie A6, A11).
     * Ein Bust lässt sich nicht aus der Zahl allein ableiten: [TrainingGame.validateTotal] lehnt
     * eine ungültige Summe mit Grund ab, die Bust-Taste ist die ausdrückliche Alternative dazu.
     */
    data class Bust(val darts: Int) : VisitInput
}

/** Ein einzelner Dart, so wie er gespeichert wird. Ziel und Treffer stehen nebeneinander. */
data class RecordedDart(
    val position: Int,
    val category: HitCategory,
    val targetSegment: Int? = null,
    val targetMultiplier: Int? = null,
    val hitSegment: Int? = null,
    val hitMultiplier: Int? = null,
)

/** Eine ausgewertete Aufnahme, noch ohne Datenbank-Schlüssel. */
data class RecordedVisit(
    val value: Int,
    val dartsThrown: Int,
    val dartsCounted: Int,
    val targets: String = "",
    val restBefore: Int? = null,
    val restAfter: Int? = null,
    val bust: Boolean = false,
    val doubleAttempts: Int = 0,
    val darts: List<RecordedDart> = emptyList(),
)

/** Das Ergebnis einer Eingabe: neuer Zustand und die Aufnahme, die gespeichert wird. */
data class GameStep<S>(val state: S, val visit: RecordedVisit)

/** Was während des Spielens oben angezeigt wird. */
data class GameProgress(
    /** Der aktuelle Stand in der Maßeinheit der Übung, etwa Treffer bei A2. */
    val value: Int,
    val dartsThrown: Int,
    /** Geplante Gesamtzahl Darts. Null bei Übungen ohne feste Länge. */
    val plannedDarts: Int? = null,
    /** Aktueller Rest, nur bei Übungen mit Countdown gesetzt (A6, A11). */
    val rest: Int? = null,
    /** Kurze zusätzliche Zeile, z. B. "Runde 2 von 10" oder "Ziel 65, Serie 3". */
    val extra: String? = null,
)

/**
 * Eine Trainingsübung aus docs/TRAINING_GAMES.md als austauschbares Regelmodul.
 *
 * Der Zustand [S] ist unveränderlich: Die Rücknahme der letzten Aufnahme stellt einfach den
 * vorherigen Zustand wieder her (docs/ACCEPTANCE_TESTS.md, T14). Zufall und Uhr kommen von
 * außen herein, damit Tests feste Werte vorgeben können.
 */
interface TrainingGame<S : Any> {
    /** Spiel-ID aus docs/TRAINING_GAMES.md, etwa "A2". */
    val id: String

    val inputKind: InputKind

    /** Maßeinheit des Ergebnisses als Schlüssel, etwa "hits" oder "points". */
    val resultUnit: String

    /** Ob ein niedrigerer Endwert besser ist, etwa Dartzahl bei A6. Sonst gilt: höher ist besser. */
    val lowerIsBetter: Boolean get() = false

    /** Ob die Bust-Taste bei dieser Übung überhaupt angezeigt wird (X01-artige Übungen). */
    val supportsBust: Boolean get() = false

    fun start(settings: GameSettings, random: Random): S

    /** Die Ziele der nächsten Aufnahme in Kurzform, etwa "20" oder "T20,T19,Bull". */
    fun targets(state: S): List<String>

    /**
     * Ziel für den nächsten noch offenen Dart der laufenden Aufnahme, wenn sich das Ziel schon
     * während der Aufnahme ändern kann (B1, C2, D1 im Modus "Fortlaufend" – docs/TRAINING_GAMES.md).
     * [draftSoFar] sind die schon eingegebenen Einordnungen dieser Aufnahme in Eingabereihenfolge,
     * noch offene Darts als null. Andere Übungen behalten für die ganze Aufnahme einfach [targets].
     */
    fun liveTargets(state: S, draftSoFar: List<HitCategory?>): List<String> = targets(state)

    /**
     * Die Einordnungen, die der Spieler bei [InputKind.CategoryPerDart] wählen kann, in der
     * Reihenfolge der Tasten. Für andere Eingabearten leer.
     */
    fun categoryOptions(state: S): List<HitCategory> = emptyList()

    /** Darts in der nächsten Aufnahme. Bei A2 ist die letzte Aufnahme nur einen Dart lang. */
    fun dartsInNextVisit(state: S): Int

    /**
     * Prüft einen Gesamtscore, bevor er gebucht wird. Nur für [InputKind.TotalScore].
     * Null heißt: gültig. Sonst der Grund, mit dem die Oberfläche die Eingabe ablehnt.
     */
    fun validateTotal(state: S, total: Int): RejectReason? = null

    /**
     * Ob dieser Gesamtscore, wenn gebucht, die Aufnahme mit einem gültigen Checkout beendet
     * (Rest genau 0). Nur für X01-artige Übungen mit [InputKind.TotalScore]. Die Oberfläche fragt
     * in diesem Fall die tatsächliche Dartzahl nach, bevor sie bucht (docs/TRAINING_GAMES.md, A6).
     */
    fun totalFinishesWithCheckout(state: S, total: Int): Boolean = false

    /** Wertet eine Eingabe aus. Wirft [IllegalArgumentException], wenn sie nicht zur Übung passt. */
    fun apply(state: S, input: VisitInput): GameStep<S>

    fun isFinished(state: S): Boolean

    fun progress(state: S): GameProgress

    /** Das Endergebnis, das als Rekord und in der Historie steht. */
    fun resultValue(state: S): Int
}
