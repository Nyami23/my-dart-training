package app.mydart.training.logic.game

import kotlin.random.Random

/**
 * Stand einer Übung "99 Darts auf eine Zahl".
 *
 * Die Einordnungen stehen in Wurfreihenfolge, damit später Serien und der Verlauf ausgewertet
 * werden können, ohne sie zu rekonstruieren (docs/TRAINING_GAMES.md, Abschnitt "Erfassung").
 */
data class TargetPracticeState(
    val target: Int,
    val plannedDarts: Int,
    val categories: List<HitCategory> = emptyList(),
) {
    val dartsThrown: Int get() = categories.size

    /** Jeder Treffer im Zahlensegment zählt einen Punkt, unabhängig vom Ring (A2). */
    val hits: Int get() = categories.count { it == HitCategory.Hit }
}

/**
 * A2: 99 Darts auf eine frei wählbare Zahl (docs/TRAINING_GAMES.md, A2; ersetzt die früheren
 * eigenen Einträge A3 und A4, siehe docs/architecture.md, "0.4.3 · Issue #9").
 *
 * Gewertet wird binär je Dart, deshalb entsteht hier kein realer Score. Erfasst wird Treffer,
 * linker Nachbar, rechter Nachbar oder sonstiger Fehlwurf; bei Ziel 20 sind das 5 und 1, bei
 * anderen Zahlen die Nachbarn aus der Boardreihenfolge.
 */
class TargetPracticeGame(
    override val id: String,
    private val defaultTarget: Int,
) : TrainingGame<TargetPracticeState> {

    override val inputKind: InputKind = InputKind.CategoryPerDart

    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random) = TargetPracticeState(
        target = settings.target ?: defaultTarget,
        plannedDarts = settings.plannedDarts ?: DEFAULT_DARTS,
    )

    override fun targets(state: TargetPracticeState): List<String> = listOf(state.target.toString())

    override fun categoryOptions(state: TargetPracticeState): List<HitCategory> = CATEGORIES

    /** Kürzer, falls eine abweichende Dartzahl nicht glatt durch drei aufgeht. */
    override fun dartsInNextVisit(state: TargetPracticeState): Int =
        (state.plannedDarts - state.dartsThrown).coerceIn(0, DARTS_PER_VISIT)

    override fun apply(state: TargetPracticeState, input: VisitInput): GameStep<TargetPracticeState> {
        require(input is VisitInput.Categories) { "A2 erwartet eine Einordnung je Dart, nicht $input" }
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
                RecordedDart(
                    position = index,
                    category = category,
                    targetSegment = state.target,
                    // Kein Ring vorgegeben: bei A2 zählt das ganze Segment.
                    targetMultiplier = null,
                )
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: TargetPracticeState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: TargetPracticeState) = GameProgress(
        value = state.hits,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: TargetPracticeState): Int = state.hits

    companion object {
        const val UNIT_HITS = "hits"

        /** Durch 3 teilbar: 33 volle Aufnahmen statt einer unvollständigen letzten. */
        const val DEFAULT_DARTS = 99
        private const val DARTS_PER_VISIT = 3

        private val CATEGORIES = listOf(
            HitCategory.Hit,
            HitCategory.LeftNeighbour,
            HitCategory.RightNeighbour,
            HitCategory.OtherMiss,
        )
    }
}
