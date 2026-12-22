package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/** Stand von C10: Ziel wandert fest über D1 bis D20, dann Bull, immer drei Darts, nur Statistik. */
data class DoublesTourState(
    val index: Int = 0,
    val dartsThrown: Int = 0,
    val totalHits: Int = 0,
) {
    val finished: Boolean get() = index >= DoublesTourGame.SEQUENCE.size
    val currentTarget: Int get() = DoublesTourGame.SEQUENCE[index.coerceAtMost(DoublesTourGame.SEQUENCE.lastIndex)]
}

/**
 * C10 3 Darts Doubles: D1 bis D20 und Bull, je drei Darts, nur statistische Auswertung
 * (docs/TRAINING_GAMES.md, C10). Anders als C2 oder C7 wechselt das Ziel nach jeder Aufnahme ohne
 * Bedingung weiter, es gibt weder ein Treffer-Minimum noch ein Sammeln über mehrere Aufnahmen.
 */
class DoublesTourGame : TrainingGame<DoublesTourState> {
    override val id: String = "C10"
    override val inputKind: InputKind = InputKind.HitCount
    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random) = DoublesTourState()

    override fun targets(state: DoublesTourState): List<String> = listOf(label(state.currentTarget))

    override fun dartsInNextVisit(state: DoublesTourState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: DoublesTourState, input: VisitInput): GameStep<DoublesTourState> {
        require(input is VisitInput.Hits) { "C10 erwartet eine Trefferzahl, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.count in 0..DARTS_PER_VISIT) { "Höchstens $DARTS_PER_VISIT Treffer möglich: ${input.count}" }

        val target = state.currentTarget
        val next = state.copy(
            index = state.index + 1,
            dartsThrown = state.dartsThrown + input.darts,
            totalHits = state.totalHits + input.count,
        )
        val visit = RecordedVisit(
            value = input.count,
            dartsThrown = input.darts,
            dartsCounted = input.darts,
            targets = target.toString(),
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: DoublesTourState): Boolean = state.finished

    override fun progress(state: DoublesTourState) = GameProgress(
        value = state.totalHits,
        dartsThrown = state.dartsThrown,
        plannedDarts = SEQUENCE.size * DARTS_PER_VISIT,
    )

    override fun resultValue(state: DoublesTourState): Int = state.totalHits

    companion object {
        const val UNIT_HITS = "hits"
        private const val DARTS_PER_VISIT = 3

        /** D1 bis D20, zuletzt Bull. */
        val SEQUENCE: List<Int> = (1..20).toList() + DartField.BULL_SEGMENT

        private fun label(segment: Int): String = if (segment == DartField.BULL_SEGMENT) "Bull" else "D$segment"
    }
}
