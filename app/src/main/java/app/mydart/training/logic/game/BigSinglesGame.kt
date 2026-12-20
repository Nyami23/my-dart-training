package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von B3: eine feste Zielfolge 1 bis 20, je eine Aufnahme (drei Darts) pro Zahl. */
data class BigSinglesState(
    val index: Int = 0,
    val categories: List<HitCategory> = emptyList(),
) {
    val finished: Boolean get() = index >= 20
    val hits: Int get() = categories.count { it == HitCategory.Hit }
}

/**
 * B3 Big Singles: 1 bis 20, je drei Darts auf das große Single zwischen Triple- und Doppelring.
 * Nur das große Single zählt als Treffer, das kleine Single zwischen Bull und Triplering zählt
 * als Fehlwurf (docs/TRAINING_GAMES.md, B3). Nach jeder Aufnahme wechselt die Zahl unabhängig vom
 * Ergebnis (Vorschlag aus der Spezifikation).
 */
class BigSinglesGame : TrainingGame<BigSinglesState> {
    override val id: String = "B3"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random) = BigSinglesState()

    override fun targets(state: BigSinglesState): List<String> =
        if (state.finished) emptyList() else listOf((state.index + 1).toString())

    override fun categoryOptions(state: BigSinglesState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: BigSinglesState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: BigSinglesState, input: VisitInput): GameStep<BigSinglesState> {
        require(input is VisitInput.Categories) { "B3 erwartet eine Einordnung je Dart, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.values.size == DARTS_PER_VISIT) {
            "Diese Aufnahme hat $DARTS_PER_VISIT Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val target = state.index + 1
        val next = state.copy(index = state.index + 1, categories = state.categories + input.values)
        val visit = RecordedVisit(
            value = input.values.count { it == HitCategory.Hit },
            dartsThrown = DARTS_PER_VISIT,
            dartsCounted = DARTS_PER_VISIT,
            targets = target.toString(),
            darts = input.values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category, targetSegment = target)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: BigSinglesState): Boolean = state.finished

    override fun progress(state: BigSinglesState) = GameProgress(
        value = state.hits,
        dartsThrown = state.categories.size,
        plannedDarts = 20 * DARTS_PER_VISIT,
    )

    override fun resultValue(state: BigSinglesState): Int = state.hits

    companion object {
        const val UNIT_HITS = "hits"
        private const val DARTS_PER_VISIT = 3

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)
    }
}
