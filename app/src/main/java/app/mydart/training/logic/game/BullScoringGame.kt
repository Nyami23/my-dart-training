package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von E5: geworfene Kategorien je Dart in Wurfreihenfolge, kein vorgegebenes Ziel. */
data class BullScoringState(
    val plannedDarts: Int,
    val categories: List<HitCategory> = emptyList(),
) {
    val dartsThrown: Int get() = categories.size
    val points: Int get() = categories.sumOf { BullPracticeGame.pointsOf(it) }
}

/**
 * E5 Bull Scoring: 60 Darts frei auf das Bull, Ergebnis 25 je äußerem Bull plus 50 je Bullseye
 * (docs/TRAINING_GAMES.md, E5).
 *
 * Vorschlag: Die Spezifikation sieht eine reine Zählung von 25ern und 50ern je Aufnahme vor (zwei
 * Zahlen statt einer Dart-für-Dart-Einordnung). Da E1 bereits dieselbe Miss/25/50-Einordnung pro
 * Dart anbietet, wird sie hier wiederverwendet statt einer eigenen Eingabeart nur für diese eine
 * Übung: Die Zählbedingung (Summe ≤ Dartzahl) ist damit automatisch erfüllt, die Formel bleibt
 * exakt gleich, nur die Bedienung erfasst jeden Dart einzeln statt zweier Summen. Das optionale
 * Zielspiel ab 500 Punkten aus der Spezifikation ist noch nicht umgesetzt (offener Punkt).
 */
class BullScoringGame : TrainingGame<BullScoringState> {
    override val id: String = "E5"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_POINTS

    override fun start(settings: GameSettings, random: Random) = BullScoringState(
        plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS,
    )

    override fun targets(state: BullScoringState): List<String> = listOf(TARGET_LABEL)

    override fun categoryOptions(state: BullScoringState): List<HitCategory> = BullPracticeGame.CATEGORIES

    override fun dartsInNextVisit(state: BullScoringState): Int =
        (state.plannedDarts - state.dartsThrown).coerceIn(0, DARTS_PER_VISIT)

    override fun apply(state: BullScoringState, input: VisitInput): GameStep<BullScoringState> {
        require(input is VisitInput.Categories) { "E5 erwartet eine Einordnung je Dart, nicht $input" }
        val expected = dartsInNextVisit(state)
        require(expected > 0) { "Die Übung ist bereits beendet" }
        require(input.values.size == expected) {
            "Diese Aufnahme hat $expected Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in BullPracticeGame.CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val next = state.copy(categories = state.categories + input.values)
        val visit = RecordedVisit(
            value = input.values.sumOf { BullPracticeGame.pointsOf(it) },
            dartsThrown = expected,
            dartsCounted = expected,
            targets = TARGET_LABEL,
            darts = input.values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: BullScoringState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: BullScoringState) = GameProgress(
        value = state.points,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: BullScoringState): Int = state.points

    companion object {
        const val UNIT_POINTS = "points"
        const val DEFAULT_PLANNED_DARTS = 60
        private const val DARTS_PER_VISIT = 3
        const val TARGET_LABEL = "Bull"
    }
}
