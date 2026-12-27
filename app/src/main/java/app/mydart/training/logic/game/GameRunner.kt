package app.mydart.training.logic.game

import app.mydart.training.logic.RejectReason
import kotlin.random.Random

/**
 * Führt eine Übung aus und merkt sich die Zustände für die Rücknahme.
 *
 * Der Halter verbirgt den Zustandstyp der Übung: Das ViewModel arbeitet mit `GameRunner<*>` und
 * kommt trotzdem an alles heran, was der Spielbildschirm braucht.
 */
class GameRunner<S : Any> private constructor(
    private val game: TrainingGame<S>,
    initial: S,
) {
    /** Die Zustände vor jeder gespielten Aufnahme, der jüngste zuletzt. */
    private val previousStates = ArrayDeque<S>()

    var state: S = initial
        private set

    val gameId: String get() = game.id
    val inputKind: InputKind get() = game.inputKind
    val resultUnit: String get() = game.resultUnit
    val targets: List<String> get() = game.targets(state)
    fun liveTargets(draftSoFar: List<HitCategory?>): List<String> = game.liveTargets(state, draftSoFar)
    val categoryOptions: List<HitCategory> get() = game.categoryOptions(state)
    val dartsInNextVisit: Int get() = game.dartsInNextVisit(state)
    val progress: GameProgress get() = game.progress(state)
    val isFinished: Boolean get() = game.isFinished(state)
    val resultValue: Int get() = game.resultValue(state)
    val lowerIsBetter: Boolean get() = game.lowerIsBetter
    val supportsBust: Boolean get() = game.supportsBust

    fun validateTotal(total: Int): RejectReason? = game.validateTotal(state, total)
    fun totalFinishesWithCheckout(total: Int): Boolean = game.totalFinishesWithCheckout(state, total)

    /** Zahl der gespielten Aufnahmen, zugleich die Position der nächsten. */
    val visitCount: Int get() = previousStates.size

    val canUndo: Boolean get() = previousStates.isNotEmpty()

    fun apply(input: VisitInput): RecordedVisit {
        val step = game.apply(state, input)
        previousStates.addLast(state)
        state = step.state
        return step.visit
    }

    /** Nimmt die letzte Aufnahme zurück. Liefert false, wenn es nichts zurückzunehmen gibt. */
    fun undo(): Boolean {
        val previous = previousStates.removeLastOrNull() ?: return false
        state = previous
        return true
    }

    companion object {
        fun <S : Any> start(game: TrainingGame<S>, settings: GameSettings, random: Random): GameRunner<S> =
            GameRunner(game, game.start(settings, random))

        /**
         * Baut eine unterbrochene Einheit wieder auf, indem die gespeicherten Aufnahmen erneut
         * ausgewertet werden (docs/ACCEPTANCE_TESTS.md, T16).
         *
         * Nachrechnen statt Zwischenstand speichern: So bleibt immer nur eine Wahrheit im Spiel,
         * und ein Fortsetzen kann nicht von den gespeicherten Aufnahmen abweichen. Es setzt
         * voraus, dass dieselben Einstellungen und derselbe Zufall verwendet werden.
         */
        fun <S : Any> resume(
            game: TrainingGame<S>,
            settings: GameSettings,
            random: Random,
            inputs: List<VisitInput>,
        ): GameRunner<S> {
            val runner = GameRunner(game, game.start(settings, random))
            inputs.forEach(runner::apply)
            return runner
        }
    }
}
