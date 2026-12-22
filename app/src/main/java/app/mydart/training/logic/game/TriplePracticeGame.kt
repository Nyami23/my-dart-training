package app.mydart.training.logic.game

import kotlin.random.Random

/**
 * Stand einer Übung "100 Darts auf ein Triple".
 *
 * Die Einordnungen stehen in Wurfreihenfolge, damit später Serien und der Verlauf ausgewertet
 * werden können, ohne sie zu rekonstruieren (wie bei C4, docs/TRAINING_GAMES.md).
 */
data class TriplePracticeState(
    val target: Int,
    val plannedDarts: Int,
    val categories: List<HitCategory> = emptyList(),
) {
    val dartsThrown: Int get() = categories.size
    val hits: Int get() = categories.count { it == HitCategory.Hit }
}

/**
 * D3 100 Darts at Triple: 100 Darts auf ein frei wählbares Triple, voreingestellt T20
 * (docs/TRAINING_GAMES.md, D3). Gewertet wird binär je Dart: Treffer, innen (kleines Single statt
 * Triple), außen (großes Single statt Triple), Doppel (noch weiter außen als das große Single),
 * linker Nachbar, rechter Nachbar oder sonstiger Fehlwurf — eine Kategorie mehr als bei C4, weil
 * zwischen Triple und Bande beim Triple zwei Flächen liegen (großes Single, dann Doppel), bei
 * einem Doppel dagegen nur die Bande.
 *
 * Die letzte Aufnahme kann kürzer sein, da 100 nicht glatt durch drei Darts aufgeht (wie bei C4).
 */
class TriplePracticeGame : TrainingGame<TriplePracticeState> {
    override val id: String = "D3"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random) = TriplePracticeState(
        target = settings.target ?: DEFAULT_TARGET,
        plannedDarts = settings.plannedDarts ?: DEFAULT_DARTS,
    )

    override fun targets(state: TriplePracticeState): List<String> = listOf(state.target.toString())

    override fun categoryOptions(state: TriplePracticeState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: TriplePracticeState): Int =
        (state.plannedDarts - state.dartsThrown).coerceIn(0, DARTS_PER_VISIT)

    override fun apply(state: TriplePracticeState, input: VisitInput): GameStep<TriplePracticeState> {
        require(input is VisitInput.Categories) { "D3 erwartet eine Einordnung je Dart, nicht $input" }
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
                RecordedDart(position = index, category = category, targetSegment = state.target, targetMultiplier = 3)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: TriplePracticeState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: TriplePracticeState) = GameProgress(
        value = state.hits,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: TriplePracticeState): Int = state.hits

    companion object {
        const val UNIT_HITS = "hits"
        const val DEFAULT_TARGET = 20
        const val DEFAULT_DARTS = 100
        private const val DARTS_PER_VISIT = 3

        private val CATEGORIES = listOf(
            HitCategory.Hit,
            HitCategory.InnerMiss,
            HitCategory.OuterMiss,
            HitCategory.DoubleMiss,
            HitCategory.LeftNeighbour,
            HitCategory.RightNeighbour,
            HitCategory.OtherMiss,
        )
    }
}
