package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von D8: geworfene Felder in Wurfreihenfolge, kein vorgegebenes Ziel. */
data class TripleChallengeState(
    val plannedDarts: Int,
    val darts: List<app.mydart.training.logic.DartField> = emptyList(),
) {
    val dartsThrown: Int get() = darts.size
    val hits: Int get() = darts.count { it.segment in VALID_SEGMENTS && it.multiplier == 3 }

    companion object {
        /** T10 bis T20 einschließlich (docs/TRAINING_GAMES.md, D8). */
        val VALID_SEGMENTS = 10..20
    }
}

/**
 * D8 Triple Challenge: 99 Darts frei gezielt, jedes Triple von T10 bis T20 einschließlich zählt
 * einen Punkt (docs/TRAINING_GAMES.md, D8). Kein von außen vorgegebenes Ziel – die Oberfläche
 * zeigt deshalb vor den Ringtasten eine Zahlenauswahl, wie bei B7 Grouping.
 */
class TripleChallengeGame : TrainingGame<TripleChallengeState> {
    override val id: String = "D8"
    override val inputKind: InputKind = InputKind.FieldPerDart
    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random) = TripleChallengeState(
        plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS,
    )

    override fun targets(state: TripleChallengeState): List<String> = emptyList()

    override fun dartsInNextVisit(state: TripleChallengeState): Int =
        (state.plannedDarts - state.dartsThrown).coerceAtMost(DARTS_PER_VISIT).coerceAtLeast(0)

    override fun apply(state: TripleChallengeState, input: VisitInput): GameStep<TripleChallengeState> {
        require(input is VisitInput.Fields) { "D8 erwartet Felder pro Dart, nicht $input" }
        require(!isFinished(state)) { "Die Übung ist bereits beendet" }
        val thrown = input.values.filterNotNull()
        require(thrown.isNotEmpty()) { "Mindestens ein Dart wird erwartet" }

        val next = state.copy(darts = state.darts + thrown)
        val recordedDarts = thrown.mapIndexed { position, dart ->
            val hit = dart.segment in TripleChallengeState.VALID_SEGMENTS && dart.multiplier == 3
            RecordedDart(
                position = position,
                category = if (hit) HitCategory.Hit else HitCategory.OtherMiss,
                hitSegment = dart.segment,
                hitMultiplier = dart.multiplier,
            )
        }
        val gained = recordedDarts.count { it.category == HitCategory.Hit }
        val visit = RecordedVisit(
            value = gained,
            dartsThrown = thrown.size,
            dartsCounted = thrown.size,
            darts = recordedDarts,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: TripleChallengeState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: TripleChallengeState) = GameProgress(
        value = state.hits,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: TripleChallengeState): Int = state.hits

    companion object {
        const val UNIT_HITS = "hits"
        const val DEFAULT_PLANNED_DARTS = 99
        private const val DARTS_PER_VISIT = 3
    }
}
