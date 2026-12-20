package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von B5: eine frei gewählte Zahl, 99 Darts, beide Singleflächen zählen als Treffer. */
data class SingleChallengeState(
    val target: Int,
    val plannedDarts: Int,
    val categories: List<HitCategory> = emptyList(),
) {
    val dartsThrown: Int get() = categories.size
    val hits: Int get() = categories.count { it == HitCategory.Hit }
}

/**
 * B5 Single Challenge: 99 Darts auf eine gewählte Zahl, beide Singleflächen (klein und groß)
 * zählen als Treffer, jeder andere Ring als Fehlwurf (docs/TRAINING_GAMES.md, B5). Gezeigt werden
 * Treffer und Trefferquote, wie bei den übrigen Zielübungen (A2 bis A4).
 */
class SingleChallengeGame : TrainingGame<SingleChallengeState> {
    override val id: String = "B5"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random) = SingleChallengeState(
        target = settings.target ?: DEFAULT_TARGET,
        plannedDarts = settings.plannedDarts ?: DEFAULT_DARTS,
    )

    override fun targets(state: SingleChallengeState): List<String> = listOf(state.target.toString())

    override fun categoryOptions(state: SingleChallengeState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: SingleChallengeState): Int =
        (state.plannedDarts - state.dartsThrown).coerceIn(0, DARTS_PER_VISIT)

    override fun apply(state: SingleChallengeState, input: VisitInput): GameStep<SingleChallengeState> {
        require(input is VisitInput.Categories) { "B5 erwartet eine Einordnung je Dart, nicht $input" }
        val expected = dartsInNextVisit(state)
        require(expected > 0) { "Die Übung ist bereits beendet" }
        require(input.values.size == expected) {
            "Diese Aufnahme hat $expected Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val next = state.copy(categories = state.categories + input.values)
        val visit = RecordedVisit(
            value = input.values.count { it == HitCategory.Hit },
            dartsThrown = expected,
            dartsCounted = expected,
            targets = state.target.toString(),
            darts = input.values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category, targetSegment = state.target)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: SingleChallengeState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: SingleChallengeState) = GameProgress(
        value = state.hits,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: SingleChallengeState): Int = state.hits

    companion object {
        const val UNIT_HITS = "hits"
        const val DEFAULT_TARGET = 20
        const val DEFAULT_DARTS = 99
        private const val DARTS_PER_VISIT = 3

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)
    }
}
