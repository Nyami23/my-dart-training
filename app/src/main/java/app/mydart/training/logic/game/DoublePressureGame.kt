package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von C11: feste Leiter von Doppeln, aktuelle Stufe steigt oder sinkt mit jeder Aufnahme. */
data class DoublePressureState(
    val ladder: List<Int>,
    val level: Int = 0,
    val plannedDarts: Int,
    val dartsThrown: Int = 0,
    val success: Boolean = false,
) {
    val finished: Boolean get() = success || dartsThrown >= plannedDarts
    val currentTarget: Int get() = ladder[level.coerceIn(0, ladder.lastIndex)]
}

/**
 * C11 Double Pressure: eine feste Leiter von Doppeln, voreingestellt D20/D16/D10
 * (docs/TRAINING_GAMES.md, C11). Mindestens ein Treffer je Aufnahme bringt eine Stufe weiter,
 * sonst geht es eine Stufe zurück, höchstens bis zur ersten Stufe. Erfolg ist, oben anzukommen;
 * sonst endet die Übung nach der geplanten Dartzahl (voreingestellt 99).
 *
 * Vorschlag: Die Leiter kommt aus [GameSettings.extras] (Schlüssel "ladder", kommagetrennt), eine
 * eigene Auswahl in der Oberfläche ist noch nicht gebaut (docs/architecture.md, "0.4.4 · Kategorie C").
 */
class DoublePressureGame : TrainingGame<DoublePressureState> {
    override val id: String = "C11"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true

    override fun start(settings: GameSettings, random: Random): DoublePressureState {
        val ladder = settings.extra(LADDER_KEY)
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_LADDER
        return DoublePressureState(ladder = ladder, plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS)
    }

    override fun targets(state: DoublePressureState): List<String> = listOf(state.currentTarget.toString())

    override fun categoryOptions(state: DoublePressureState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: DoublePressureState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: DoublePressureState, input: VisitInput): GameStep<DoublePressureState> {
        require(input is VisitInput.Categories) { "C11 erwartet eine Einordnung je Dart, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.values.size == DARTS_PER_VISIT) {
            "Diese Aufnahme hat $DARTS_PER_VISIT Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val hits = input.values.count { it == HitCategory.Hit }
        val target = state.currentTarget
        val rawLevel = if (hits > 0) state.level + 1 else state.level - 1
        val reachedTop = rawLevel > state.ladder.lastIndex
        val next = state.copy(
            level = rawLevel.coerceIn(0, state.ladder.lastIndex),
            dartsThrown = state.dartsThrown + DARTS_PER_VISIT,
            success = state.success || reachedTop,
        )
        val visit = RecordedVisit(
            value = hits,
            dartsThrown = DARTS_PER_VISIT,
            dartsCounted = DARTS_PER_VISIT,
            targets = target.toString(),
            darts = input.values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category, targetSegment = target, targetMultiplier = 2)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: DoublePressureState): Boolean = state.finished

    override fun progress(state: DoublePressureState) = GameProgress(
        value = state.dartsThrown,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
        extra = "Stufe ${state.level + 1} von ${state.ladder.size}",
    )

    override fun resultValue(state: DoublePressureState): Int = state.dartsThrown

    companion object {
        const val UNIT_DARTS = "darts"
        const val LADDER_KEY = "ladder"
        const val DEFAULT_PLANNED_DARTS = 99
        private const val DARTS_PER_VISIT = 3

        val DEFAULT_LADDER = listOf(20, 16, 10)

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)
    }
}
