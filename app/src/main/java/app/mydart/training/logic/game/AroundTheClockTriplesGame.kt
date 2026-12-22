package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von D1: Ziel wandert fest von T1 bis T20. */
data class AroundTheClockTriplesState(
    val index: Int = 0,
    val missesOnCurrent: Int = 0,
    val dartsThrown: Int = 0,
) {
    val finished: Boolean get() = index >= AroundTheClockTriplesGame.SEQUENCE.size
    val currentTarget: Int get() =
        AroundTheClockTriplesGame.SEQUENCE[index.coerceAtMost(AroundTheClockTriplesGame.SEQUENCE.lastIndex)]
}

/**
 * D1 Around the Clock Triples: T1 aufsteigend bis T20, kein Bull, da Bull keinen Triple-Ring hat
 * (docs/TRAINING_GAMES.md, D1). Eine Aufnahme sind immer drei Darts auf dasselbe Ziel; erst nach
 * mindestens einem Treffer wechselt die nächste Aufnahme zum nächsten Ziel, sonst wiederholt sich
 * dasselbe Ziel – wie bei B1 und C2.
 *
 * Nach 15 erfolglosen Darts auf demselben Ziel wird es ohne Treffer als verfehlt markiert und die
 * Übung geht trotzdem weiter (docs/TRAINING_GAMES.md, D1), wie bei C2.
 */
class AroundTheClockTriplesGame : TrainingGame<AroundTheClockTriplesState> {
    override val id: String = "D1"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true

    override fun start(settings: GameSettings, random: Random) = AroundTheClockTriplesState()

    override fun targets(state: AroundTheClockTriplesState): List<String> = listOf("T${state.currentTarget}")

    override fun categoryOptions(state: AroundTheClockTriplesState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: AroundTheClockTriplesState): Int =
        if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(
        state: AroundTheClockTriplesState,
        input: VisitInput,
    ): GameStep<AroundTheClockTriplesState> {
        require(input is VisitInput.Categories) { "D1 erwartet eine Einordnung je Dart, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.values.size == DARTS_PER_VISIT) {
            "Diese Aufnahme hat $DARTS_PER_VISIT Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val hits = input.values.count { it == HitCategory.Hit }
        val missesInVisit = DARTS_PER_VISIT - hits
        val totalMisses = state.missesOnCurrent + missesInVisit
        val advance = hits > 0 || totalMisses >= MAX_MISSES
        val target = state.currentTarget
        val next = state.copy(
            index = if (advance) state.index + 1 else state.index,
            missesOnCurrent = if (advance) 0 else totalMisses,
            dartsThrown = state.dartsThrown + DARTS_PER_VISIT,
        )
        val visit = RecordedVisit(
            value = hits,
            dartsThrown = DARTS_PER_VISIT,
            dartsCounted = DARTS_PER_VISIT,
            targets = target.toString(),
            darts = input.values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category, targetSegment = target, targetMultiplier = 3)
            },
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: AroundTheClockTriplesState): Boolean = state.finished

    override fun progress(state: AroundTheClockTriplesState) = GameProgress(
        value = state.dartsThrown,
        dartsThrown = state.dartsThrown,
    )

    override fun resultValue(state: AroundTheClockTriplesState): Int = state.dartsThrown

    companion object {
        const val UNIT_DARTS = "darts"
        private const val DARTS_PER_VISIT = 3

        /** Nach wie vielen erfolglosen Darts auf demselben Ziel weitergegangen wird (Vorschlag, wie C2). */
        const val MAX_MISSES = 15

        /** T1 bis T20, kein Bull. */
        val SEQUENCE: List<Int> = (1..20).toList()

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)
    }
}
