package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von D7: Ziel wandert fest über T20 abwärts bis T10; Treffer sammeln sich über Aufnahmen. */
data class TripleLockState(
    val index: Int = 0,
    val hitsOnCurrent: Int = 0,
    val dartsThrown: Int = 0,
) {
    val finished: Boolean get() = index >= TripleLockGame.SEQUENCE.size
    val currentTarget: Int get() = TripleLockGame.SEQUENCE[index.coerceAtMost(TripleLockGame.SEQUENCE.lastIndex)]
}

/**
 * D7 Triple Lock: T20 abwärts bis T10. Je fünf Treffer auf ein Ziel sammeln, über beliebig viele
 * Aufnahmen, erst nach abgeschlossener Aufnahme wechseln (docs/TRAINING_GAMES.md, D7) – wie C7,
 * aber mit fünf statt drei Treffern und ohne Bull (kein Triple-Ring dort).
 */
class TripleLockGame : TrainingGame<TripleLockState> {
    override val id: String = "D7"
    override val inputKind: InputKind = InputKind.HitCount
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true

    override fun start(settings: GameSettings, random: Random) = TripleLockState()

    override fun targets(state: TripleLockState): List<String> = listOf("T${state.currentTarget}")

    override fun dartsInNextVisit(state: TripleLockState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: TripleLockState, input: VisitInput): GameStep<TripleLockState> {
        require(input is VisitInput.Hits) { "D7 erwartet eine Trefferzahl, nicht $input" }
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

    override fun isFinished(state: TripleLockState): Boolean = state.finished

    override fun progress(state: TripleLockState) = GameProgress(
        value = state.dartsThrown,
        dartsThrown = state.dartsThrown,
        extra = "T${state.currentTarget} · ${state.hitsOnCurrent}/$HITS_NEEDED",
    )

    override fun resultValue(state: TripleLockState): Int = state.dartsThrown

    companion object {
        const val UNIT_DARTS = "darts"
        private const val DARTS_PER_VISIT = 3
        private const val HITS_NEEDED = 5

        /** T20 abwärts bis T10. */
        val SEQUENCE: List<Int> = (20 downTo 10).toList()
    }
}
