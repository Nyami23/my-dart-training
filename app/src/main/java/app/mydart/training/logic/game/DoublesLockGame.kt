package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/** Stand von C7: Ziel wandert fest über D1 bis D20, dann Bull; Treffer sammeln sich über Aufnahmen. */
data class DoublesLockState(
    val index: Int = 0,
    val hitsOnCurrent: Int = 0,
    val dartsThrown: Int = 0,
) {
    val finished: Boolean get() = index >= DoublesLockGame.SEQUENCE.size
    val currentTarget: Int get() = DoublesLockGame.SEQUENCE[index.coerceAtMost(DoublesLockGame.SEQUENCE.lastIndex)]
}

/**
 * C7 Doubles Lock: D1 bis D20, zuletzt Bull. Je drei Treffer auf ein Ziel sammeln, über beliebig
 * viele Aufnahmen (docs/TRAINING_GAMES.md, C7). Erst wenn drei Treffer auf dem aktuellen Ziel
 * erreicht sind, wechselt die nächste Aufnahme zum nächsten Ziel.
 *
 * Vorschlag aus der Spezifikation übernommen: nach jeder Aufnahme wechseln, auch wenn das Ziel
 * noch nicht "gesperrt" ist; der Dartbedarf je Ziel ergibt sich aus den gespeicherten Aufnahmen.
 */
class DoublesLockGame : TrainingGame<DoublesLockState> {
    override val id: String = "C7"
    override val inputKind: InputKind = InputKind.HitCount
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true

    override fun start(settings: GameSettings, random: Random) = DoublesLockState()

    override fun targets(state: DoublesLockState): List<String> = listOf(label(state.currentTarget))

    override fun dartsInNextVisit(state: DoublesLockState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: DoublesLockState, input: VisitInput): GameStep<DoublesLockState> {
        require(input is VisitInput.Hits) { "C7 erwartet eine Trefferzahl, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.count in 0..DARTS_PER_VISIT) { "Höchstens $DARTS_PER_VISIT Treffer möglich: ${input.count}" }

        val target = state.currentTarget
        val totalHits = state.hitsOnCurrent + input.count
        val locked = totalHits >= HITS_NEEDED
        val next = state.copy(
            index = if (locked) state.index + 1 else state.index,
            hitsOnCurrent = if (locked) 0 else totalHits,
            dartsThrown = state.dartsThrown + input.darts,
        )
        val visit = RecordedVisit(
            value = input.count,
            dartsThrown = input.darts,
            dartsCounted = input.darts,
            targets = target.toString(),
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: DoublesLockState): Boolean = state.finished

    override fun progress(state: DoublesLockState) = GameProgress(
        value = state.dartsThrown,
        dartsThrown = state.dartsThrown,
        extra = "${label(state.currentTarget)} · ${state.hitsOnCurrent}/$HITS_NEEDED",
    )

    override fun resultValue(state: DoublesLockState): Int = state.dartsThrown

    companion object {
        const val UNIT_DARTS = "darts"
        private const val DARTS_PER_VISIT = 3
        private const val HITS_NEEDED = 3

        /** D1 bis D20, zuletzt Bull. */
        val SEQUENCE: List<Int> = (1..20).toList() + DartField.BULL_SEGMENT

        private fun label(segment: Int): String = if (segment == DartField.BULL_SEGMENT) "Bull" else "D$segment"
    }
}
