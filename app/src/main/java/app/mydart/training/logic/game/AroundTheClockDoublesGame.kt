package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/** Stand von C2: Ziel wandert fest von D20 abwärts bis D1, dann Bull. */
data class AroundTheClockDoublesState(
    val index: Int = 0,
    val missesOnCurrent: Int = 0,
    val dartsThrown: Int = 0,
    val advanceMode: AroundTheClockAdvance = AroundTheClockAdvance.PerVisit,
) {
    val finished: Boolean get() = index >= AroundTheClockDoublesGame.SEQUENCE.size
    val currentTarget: Int get() =
        AroundTheClockDoublesGame.SEQUENCE[index.coerceAtMost(AroundTheClockDoublesGame.SEQUENCE.lastIndex)]
}

/**
 * C2 Around the Clock Doubles: D20 abwärts bis D1, zuletzt Bull (docs/TRAINING_GAMES.md, C2).
 * Eine Aufnahme sind immer drei Darts; ob das Ziel dabei fest bleibt oder nach jedem Treffer
 * sofort weiterwandert, bestimmt [AroundTheClockDoublesState.advanceMode] – wie bei B1 (Around the
 * Clock), Vorschlag: eine zweite, frei wählbare Spielart dazu.
 *
 * Nach 15 erfolglosen Darts auf demselben Ziel wird es ohne Treffer als verfehlt markiert und die
 * Übung geht trotzdem weiter, sonst könnte ein einzelnes Doppel die ganze Einheit blockieren
 * (docs/TRAINING_GAMES.md, C2).
 */
class AroundTheClockDoublesGame : TrainingGame<AroundTheClockDoublesState> {
    override val id: String = "C2"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true

    override fun start(settings: GameSettings, random: Random) =
        AroundTheClockDoublesState(advanceMode = advanceModeFrom(settings))

    override fun targets(state: AroundTheClockDoublesState): List<String> = listOf(label(state.currentTarget))

    override fun liveTargets(state: AroundTheClockDoublesState, draftSoFar: List<HitCategory?>): List<String> {
        if (state.advanceMode != AroundTheClockAdvance.PerHit) return targets(state)
        var index = state.index
        var misses = state.missesOnCurrent
        for (category in draftSoFar) {
            if (category == null || index >= SEQUENCE.size) continue
            if (category == HitCategory.Hit) {
                index++
                misses = 0
            } else {
                misses++
                if (misses >= MAX_MISSES) {
                    index++
                    misses = 0
                }
            }
        }
        return listOf(label(SEQUENCE[index.coerceAtMost(SEQUENCE.lastIndex)]))
    }

    override fun categoryOptions(state: AroundTheClockDoublesState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: AroundTheClockDoublesState): Int =
        if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(
        state: AroundTheClockDoublesState,
        input: VisitInput,
    ): GameStep<AroundTheClockDoublesState> {
        require(input is VisitInput.Categories) { "C2 erwartet eine Einordnung je Dart, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.values.size == DARTS_PER_VISIT) {
            "Diese Aufnahme hat $DARTS_PER_VISIT Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        return if (state.advanceMode == AroundTheClockAdvance.PerHit) {
            applyPerHit(state, input.values)
        } else {
            applyPerVisit(state, input.values)
        }
    }

    private fun applyPerVisit(
        state: AroundTheClockDoublesState,
        values: List<HitCategory>,
    ): GameStep<AroundTheClockDoublesState> {
        val hits = values.count { it == HitCategory.Hit }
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
            darts = values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category, targetSegment = target, targetMultiplier = 2)
            },
        )
        return GameStep(next, visit)
    }

    /**
     * Jeder Treffer schaltet das Ziel sofort weiter, auch innerhalb dieser Aufnahme; der
     * 15-Fehlwurf-Deckel gilt dabei je Ziel, nicht je Aufnahme. Ist die Folge schon durchlaufen,
     * zählen überzählige Darts der Aufnahme nur noch mit, ohne Wirkung.
     */
    private fun applyPerHit(
        state: AroundTheClockDoublesState,
        values: List<HitCategory>,
    ): GameStep<AroundTheClockDoublesState> {
        var index = state.index
        var misses = state.missesOnCurrent
        val darts = values.mapIndexed { position, category ->
            val target = SEQUENCE[index.coerceAtMost(SEQUENCE.lastIndex)]
            if (index < SEQUENCE.size) {
                if (category == HitCategory.Hit) {
                    index++
                    misses = 0
                } else {
                    misses++
                    if (misses >= MAX_MISSES) {
                        index++
                        misses = 0
                    }
                }
            }
            RecordedDart(position = position, category = category, targetSegment = target, targetMultiplier = 2)
        }
        val next = state.copy(index = index, missesOnCurrent = misses, dartsThrown = state.dartsThrown + DARTS_PER_VISIT)
        val visit = RecordedVisit(
            value = values.count { it == HitCategory.Hit },
            dartsThrown = DARTS_PER_VISIT,
            dartsCounted = DARTS_PER_VISIT,
            targets = darts.map { it.targetSegment!! }.distinct().joinToString(",") { label(it) },
            darts = darts,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: AroundTheClockDoublesState): Boolean = state.finished

    override fun progress(state: AroundTheClockDoublesState) = GameProgress(
        value = state.dartsThrown,
        dartsThrown = state.dartsThrown,
    )

    override fun resultValue(state: AroundTheClockDoublesState): Int = state.dartsThrown

    companion object {
        const val UNIT_DARTS = "darts"
        private const val DARTS_PER_VISIT = 3

        /** Nach wie vielen erfolglosen Darts auf demselben Ziel weitergegangen wird (Vorschlag). */
        const val MAX_MISSES = 15

        /** D20 abwärts bis D1, zuletzt Bull (jede der beiden Bullflächen zählt als Treffer). */
        val SEQUENCE: List<Int> = (20 downTo 1).toList() + DartField.BULL_SEGMENT

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)

        private fun label(segment: Int): String = if (segment == DartField.BULL_SEGMENT) "Bull" else "D$segment"
    }
}
