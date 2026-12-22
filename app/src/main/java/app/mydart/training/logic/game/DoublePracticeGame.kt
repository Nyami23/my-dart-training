package app.mydart.training.logic.game

import kotlin.random.Random

/**
 * Stand einer Übung "100 Darts auf ein Doppel".
 *
 * Die Einordnungen stehen in Wurfreihenfolge, damit später Serien und der Verlauf ausgewertet
 * werden können, ohne sie zu rekonstruieren (wie bei A2, docs/TRAINING_GAMES.md).
 */
data class DoublePracticeState(
    val target: Int,
    val plannedDarts: Int,
    val categories: List<HitCategory> = emptyList(),
) {
    val dartsThrown: Int get() = categories.size
    val hits: Int get() = categories.count { it == HitCategory.Hit }
}

/**
 * C4 100 Darts at Double: 100 Darts auf ein frei wählbares Doppel, voreingestellt D20
 * (docs/TRAINING_GAMES.md, C4). Gewertet wird binär je Dart: Treffer, innen (großes Single statt
 * Doppel), außen (Draht oder daneben), linker Nachbar, rechter Nachbar oder sonstiger Fehlwurf.
 *
 * Die letzte Aufnahme kann kürzer sein, da 100 nicht glatt durch drei Darts aufgeht (wie bei A2).
 */
class DoublePracticeGame : TrainingGame<DoublePracticeState> {
    override val id: String = "C4"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random) = DoublePracticeState(
        target = settings.target ?: DEFAULT_TARGET,
        plannedDarts = settings.plannedDarts ?: DEFAULT_DARTS,
    )

    override fun targets(state: DoublePracticeState): List<String> = listOf(state.target.toString())

    override fun categoryOptions(state: DoublePracticeState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: DoublePracticeState): Int =
        (state.plannedDarts - state.dartsThrown).coerceIn(0, DARTS_PER_VISIT)

    override fun apply(state: DoublePracticeState, input: VisitInput): GameStep<DoublePracticeState> {
        require(input is VisitInput.Categories) { "C4 erwartet eine Einordnung je Dart, nicht $input" }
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
                RecordedDart(position = index, category = category, targetSegment = state.target, targetMultiplier = 2)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: DoublePracticeState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: DoublePracticeState) = GameProgress(
        value = state.hits,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: DoublePracticeState): Int = state.hits

    companion object {
        const val UNIT_HITS = "hits"
        const val DEFAULT_TARGET = 20
        const val DEFAULT_DARTS = 100
        private const val DARTS_PER_VISIT = 3

        private val CATEGORIES = listOf(
            HitCategory.Hit,
            HitCategory.InnerMiss,
            HitCategory.OuterMiss,
            HitCategory.LeftNeighbour,
            HitCategory.RightNeighbour,
            HitCategory.OtherMiss,
        )
    }
}
