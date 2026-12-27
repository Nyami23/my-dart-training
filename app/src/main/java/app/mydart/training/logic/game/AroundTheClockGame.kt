package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/** Wann die nächste Zielzahl von B1, C2 oder D1 dran ist (docs/TRAINING_GAMES.md). */
enum class AroundTheClockAdvance {
    /** Heutiges Verhalten: drei Darts fest auf dieselbe Zahl, Wechsel erst mit der nächsten Aufnahme. */
    PerVisit,

    /** Wechsel sofort nach einem Treffer, auch innerhalb derselben Aufnahme. */
    PerHit,
}

internal fun advanceModeFrom(settings: GameSettings): AroundTheClockAdvance =
    if (settings.extra(GameExtras.ADVANCE_MODE_KEY) == GameExtras.ADVANCE_PER_HIT) {
        AroundTheClockAdvance.PerHit
    } else {
        AroundTheClockAdvance.PerVisit
    }

/**
 * Stand von B1: ein Ziel wandert fest von 1 bis 20 und zuletzt auf Bull, je eine Aufnahme pro
 * Ziel, bis mindestens ein Treffer fällt (docs/TRAINING_GAMES.md, B1).
 */
data class AroundTheClockState(
    val index: Int = 0,
    val dartsThrown: Int = 0,
    val advanceMode: AroundTheClockAdvance = AroundTheClockAdvance.PerVisit,
) {
    val finished: Boolean get() = index >= AroundTheClockGame.SEQUENCE.size
    val currentTarget: Int get() = AroundTheClockGame.SEQUENCE[index.coerceAtMost(AroundTheClockGame.SEQUENCE.lastIndex)]
}

/**
 * B1 Around the Clock: 1 bis 20 aufsteigend, danach Bull. Jeder Ring der Zielzahl zählt als
 * Treffer. Eine Aufnahme sind immer drei Darts; ob das Ziel dabei fest bleibt oder nach jedem
 * Treffer sofort weiterwandert, bestimmt [AroundTheClockState.advanceMode] (docs/TRAINING_GAMES.md,
 * B1, und Vorschlag: eine zweite, frei wählbare Spielart dazu). Gewertet wird die Gesamtzahl
 * geworfener Darts, weniger ist besser.
 */
class AroundTheClockGame : TrainingGame<AroundTheClockState> {
    override val id: String = "B1"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true

    override fun start(settings: GameSettings, random: Random) = AroundTheClockState(advanceMode = advanceModeFrom(settings))

    override fun targets(state: AroundTheClockState): List<String> = listOf(label(state.currentTarget))

    override fun liveTargets(state: AroundTheClockState, draftSoFar: List<HitCategory?>): List<String> {
        if (state.advanceMode != AroundTheClockAdvance.PerHit) return targets(state)
        val hitsSoFar = draftSoFar.count { it == HitCategory.Hit }
        val index = (state.index + hitsSoFar).coerceAtMost(SEQUENCE.lastIndex)
        return listOf(label(SEQUENCE[index]))
    }

    override fun categoryOptions(state: AroundTheClockState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: AroundTheClockState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: AroundTheClockState, input: VisitInput): GameStep<AroundTheClockState> {
        require(input is VisitInput.Categories) { "B1 erwartet eine Einordnung je Dart, nicht $input" }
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

    private fun applyPerVisit(state: AroundTheClockState, values: List<HitCategory>): GameStep<AroundTheClockState> {
        val hit = values.any { it == HitCategory.Hit }
        val next = state.copy(
            index = if (hit) state.index + 1 else state.index,
            dartsThrown = state.dartsThrown + DARTS_PER_VISIT,
        )
        val target = state.currentTarget
        val visit = RecordedVisit(
            value = values.count { it == HitCategory.Hit },
            dartsThrown = DARTS_PER_VISIT,
            dartsCounted = DARTS_PER_VISIT,
            targets = target.toString(),
            darts = values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category, targetSegment = target)
            },
        )
        return GameStep(next, visit)
    }

    /**
     * Jeder Treffer schaltet das Ziel sofort weiter, auch innerhalb dieser Aufnahme. Ist die Folge
     * schon durchlaufen, zählen überzählige Darts der Aufnahme nur noch mit, ohne Wirkung.
     */
    private fun applyPerHit(state: AroundTheClockState, values: List<HitCategory>): GameStep<AroundTheClockState> {
        var index = state.index
        val darts = values.mapIndexed { position, category ->
            val target = SEQUENCE[index.coerceAtMost(SEQUENCE.lastIndex)]
            if (category == HitCategory.Hit && index < SEQUENCE.size) index++
            RecordedDart(position = position, category = category, targetSegment = target)
        }
        val next = state.copy(index = index, dartsThrown = state.dartsThrown + DARTS_PER_VISIT)
        val visit = RecordedVisit(
            value = values.count { it == HitCategory.Hit },
            dartsThrown = DARTS_PER_VISIT,
            dartsCounted = DARTS_PER_VISIT,
            targets = darts.map { it.targetSegment!! }.distinct().joinToString(",") { label(it) },
            darts = darts,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: AroundTheClockState): Boolean = state.finished

    override fun progress(state: AroundTheClockState) = GameProgress(
        value = state.dartsThrown,
        dartsThrown = state.dartsThrown,
    )

    override fun resultValue(state: AroundTheClockState): Int = state.dartsThrown

    companion object {
        const val UNIT_DARTS = "darts"
        private const val DARTS_PER_VISIT = 3

        /** 1 bis 20, zuletzt Bull (jede der beiden Bullflächen zählt als Treffer). */
        val SEQUENCE: List<Int> = (1..20).toList() + DartField.BULL_SEGMENT

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)

        private fun label(segment: Int): String = if (segment == DartField.BULL_SEGMENT) "Bull" else segment.toString()
    }
}
