package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/** Stand von C1: Score ab 27, Ziel wandert fest über D1 bis D20, dann Bull. */
data class BobsTwentySevenState(
    val index: Int = 0,
    val score: Int = BobsTwentySevenGame.START_SCORE,
    val highScore: Int = BobsTwentySevenGame.START_SCORE,
    val dartsThrown: Int = 0,
    val eliminated: Boolean = false,
) {
    val finished: Boolean get() = eliminated || index >= BobsTwentySevenGame.SEQUENCE.size
    val currentTarget: Int get() = BobsTwentySevenGame.SEQUENCE[index.coerceAtMost(BobsTwentySevenGame.SEQUENCE.lastIndex)]
}

/**
 * C1 Bob's 27: Start bei 27 Punkten, Ziel wandert über D1 bis D20 und zuletzt Bull
 * (docs/TRAINING_GAMES.md, C1). Je Aufnahme werden die Treffer (0 bis 3) gemeldet: Bei
 * mindestens einem Treffer kommt deren Anzahl mal Doppelwert dazu, bei null Treffern wird der
 * Doppelwert einmal abgezogen. Fällt der Score unter null, scheidet die Einheit sofort aus.
 *
 * Gewertet wird der Endscore, höher ist besser; bei Ausscheiden bleibt er negativ.
 */
class BobsTwentySevenGame : TrainingGame<BobsTwentySevenState> {
    override val id: String = "C1"
    override val inputKind: InputKind = InputKind.HitCount
    override val resultUnit: String = UNIT_POINTS

    override fun start(settings: GameSettings, random: Random) = BobsTwentySevenState()

    override fun targets(state: BobsTwentySevenState): List<String> = listOf(label(state.currentTarget))

    override fun dartsInNextVisit(state: BobsTwentySevenState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: BobsTwentySevenState, input: VisitInput): GameStep<BobsTwentySevenState> {
        require(input is VisitInput.Hits) { "C1 erwartet eine Trefferzahl, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.count in 0..DARTS_PER_VISIT) { "Höchstens $DARTS_PER_VISIT Treffer möglich: ${input.count}" }

        val target = state.currentTarget
        val doubleValue = if (target == DartField.BULL_SEGMENT) BULL_VALUE else target * 2
        val delta = if (input.count > 0) input.count * doubleValue else -doubleValue
        val scoreAfter = state.score + delta
        val next = state.copy(
            index = state.index + 1,
            score = scoreAfter,
            highScore = maxOf(state.highScore, scoreAfter),
            dartsThrown = state.dartsThrown + input.darts,
            eliminated = scoreAfter < 0,
        )
        val visit = RecordedVisit(
            value = delta,
            dartsThrown = input.darts,
            dartsCounted = input.darts,
            targets = target.toString(),
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: BobsTwentySevenState): Boolean = state.finished

    override fun progress(state: BobsTwentySevenState) = GameProgress(
        value = state.score,
        dartsThrown = state.dartsThrown,
        extra = "${label(state.currentTarget)} · $HIGHSCORE_LABEL ${state.highScore}",
    )

    override fun resultValue(state: BobsTwentySevenState): Int = state.score

    companion object {
        const val UNIT_POINTS = "points"
        const val START_SCORE = 27
        private const val BULL_VALUE = 50
        private const val DARTS_PER_VISIT = 3
        private const val HIGHSCORE_LABEL = "Max"

        /** D1 bis D20, zuletzt Bull. */
        val SEQUENCE: List<Int> = (1..20).toList() + DartField.BULL_SEGMENT

        private fun label(segment: Int): String = if (segment == DartField.BULL_SEGMENT) "Bull" else "D$segment"
    }
}
