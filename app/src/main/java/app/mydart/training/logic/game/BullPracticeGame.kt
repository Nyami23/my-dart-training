package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von E1: geworfene Kategorien je Dart in Wurfreihenfolge, kein vorgegebenes Ziel. */
data class BullPracticeState(
    val plannedDarts: Int,
    val categories: List<HitCategory> = emptyList(),
) {
    val dartsThrown: Int get() = categories.size
    val points: Int get() = categories.sumOf { BullPracticeGame.pointsOf(it) }
}

/**
 * E1 99 Darts at Bull: 99 Darts frei auf das Bull, pro Dart Miss, 25 (äußeres Bull) oder 50
 * (Bullseye) erfassen (docs/TRAINING_GAMES.md, E1).
 *
 * Vorschlag: Die Spezifikation führt zusätzlich künstliche Trainingspunkte (0/1/2) getrennt von
 * den echten Bullpunkten (0/25/50). Beide Skalen haben dasselbe Verhältnis (50 zählt doppelt so
 * viel wie 25), deshalb wird hier nur eine Größe geführt: die echten Bullpunkte. Das vereinfacht
 * die Architektur, ohne die Gewichtung zu verändern. Die weiteren in der Spezifikation genannten
 * Auswertungen (längste Serie, 150er, Durchschnittsvergleich) gehören wie bei allen anderen
 * Übungen zu den vollständigen Berichten aus Phase 0.7.0 (docs/ROADMAP.md).
 */
class BullPracticeGame : TrainingGame<BullPracticeState> {
    override val id: String = "E1"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_POINTS

    override fun start(settings: GameSettings, random: Random) = BullPracticeState(
        plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS,
    )

    override fun targets(state: BullPracticeState): List<String> = listOf(TARGET_LABEL)

    override fun categoryOptions(state: BullPracticeState): List<HitCategory> = CATEGORIES

    /** Kürzer, falls eine abweichende Dartzahl nicht glatt durch drei aufgeht. */
    override fun dartsInNextVisit(state: BullPracticeState): Int =
        (state.plannedDarts - state.dartsThrown).coerceIn(0, DARTS_PER_VISIT)

    override fun apply(state: BullPracticeState, input: VisitInput): GameStep<BullPracticeState> {
        require(input is VisitInput.Categories) { "E1 erwartet eine Einordnung je Dart, nicht $input" }
        val expected = dartsInNextVisit(state)
        require(expected > 0) { "Die Übung ist bereits beendet" }
        require(input.values.size == expected) {
            "Diese Aufnahme hat $expected Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val next = state.copy(categories = state.categories + input.values)
        val visit = RecordedVisit(
            value = input.values.sumOf { pointsOf(it) },
            dartsThrown = expected,
            dartsCounted = expected,
            targets = TARGET_LABEL,
            darts = input.values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: BullPracticeState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: BullPracticeState) = GameProgress(
        value = state.points,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: BullPracticeState): Int = state.points

    companion object {
        const val UNIT_POINTS = "points"
        /** Durch 3 teilbar: 33 volle Aufnahmen statt einer unvollständigen letzten. */
        const val DEFAULT_PLANNED_DARTS = 99
        private const val DARTS_PER_VISIT = 3
        const val TARGET_LABEL = "Bull"

        val CATEGORIES = listOf(HitCategory.Bullseye, HitCategory.OuterBull, HitCategory.OtherMiss)

        fun pointsOf(category: HitCategory): Int = when (category) {
            HitCategory.Bullseye -> 50
            HitCategory.OuterBull -> 25
            else -> 0
        }
    }
}
