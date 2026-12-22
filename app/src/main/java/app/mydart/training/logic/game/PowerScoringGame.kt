package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von D4: Ziel zyklisch T20/T19/T18, Treffer insgesamt gezählt. */
data class PowerScoringState(
    val plannedDarts: Int,
    val categories: List<HitCategory> = emptyList(),
) {
    val dartsThrown: Int get() = categories.size
    val hits: Int get() = categories.count { it == HitCategory.Hit }
}

/**
 * D4 Power Scoring: Ziel wechselt im festen Zyklus T20, T19, T18, je eine Aufnahme (drei Darts)
 * pro Ziel, 108 Darts insgesamt – macht 36 Darts je Ziel (docs/TRAINING_GAMES.md, D4). Jeder
 * korrekte Tripletreffer zählt einen Punkt.
 *
 * Vorschlag: Die Spezifikation nennt zusätzlich "vier Blöcke" zu neun Darts, was sich nicht zu den
 * genannten 108 Darts gesamt und 36 Darts je Ziel zusammenrechnen lässt (neun Darts je Block wären
 * zwölf Blöcke, nicht vier). Eine Block-Einteilung beeinflusst die Wertung ohnehin nicht und bleibt
 * deshalb hier unmodelliert; gezählt wird direkt über die 36 Aufnahmen hinweg.
 */
class PowerScoringGame : TrainingGame<PowerScoringState> {
    override val id: String = "D4"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_POINTS

    override fun start(settings: GameSettings, random: Random) = PowerScoringState(
        plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS,
    )

    override fun targets(state: PowerScoringState): List<String> {
        val visitIndex = state.dartsThrown / DARTS_PER_VISIT
        return listOf("T${currentTarget(visitIndex)}")
    }

    override fun categoryOptions(state: PowerScoringState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: PowerScoringState): Int =
        (state.plannedDarts - state.dartsThrown).coerceIn(0, DARTS_PER_VISIT)

    override fun apply(state: PowerScoringState, input: VisitInput): GameStep<PowerScoringState> {
        require(input is VisitInput.Categories) { "D4 erwartet eine Einordnung je Dart, nicht $input" }
        val expected = dartsInNextVisit(state)
        require(expected > 0) { "Die Übung ist bereits beendet" }
        require(input.values.size == expected) {
            "Diese Aufnahme hat $expected Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val visitIndex = state.dartsThrown / DARTS_PER_VISIT
        val target = currentTarget(visitIndex)
        val next = state.copy(categories = state.categories + input.values)
        val visit = RecordedVisit(
            value = input.values.count { it == HitCategory.Hit },
            dartsThrown = expected,
            dartsCounted = expected,
            targets = target.toString(),
            darts = input.values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category, targetSegment = target, targetMultiplier = 3)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: PowerScoringState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: PowerScoringState) = GameProgress(
        value = state.hits,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: PowerScoringState): Int = state.hits

    companion object {
        const val UNIT_POINTS = "points"
        const val DEFAULT_PLANNED_DARTS = 108
        private const val DARTS_PER_VISIT = 3

        /** T20, T19, T18 im Zyklus. */
        val TARGET_CYCLE = listOf(20, 19, 18)

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)

        private fun currentTarget(visitIndex: Int): Int = TARGET_CYCLE[visitIndex % TARGET_CYCLE.size]
    }
}
