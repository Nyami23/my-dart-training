package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/** Stand von B9: laufender Netto-Zähler für das aktuelle Ziel, 1 bis 20 dann Bull. */
data class NumberMasterState(
    val index: Int = 0,
    val net: Int = 0,
    val dartsThrown: Int = 0,
) {
    val finished: Boolean get() = index >= NumberMasterGame.SEQUENCE.size
    val currentTarget: Int get() = NumberMasterGame.SEQUENCE[index.coerceAtMost(NumberMasterGame.SEQUENCE.lastIndex)]
}

/**
 * B9 Number Master: 1 bis 20 und Bull, je Ziel zehn Treffer netto. Treffer zählt +1, Fehlwurf −1,
 * der Zähler darf negativ werden (docs/TRAINING_GAMES.md, B9). Erst wenn der Netto-Zähler zehn
 * erreicht, wechselt die nächste Aufnahme zum nächsten Ziel; der Zähler bleibt über mehrere
 * Aufnahmen hinweg erhalten, bis das gelingt.
 *
 * Vorschlag: Gewertet wird die Gesamtzahl geworfener Darts bis alle 21 Ziele erledigt sind,
 * weniger ist besser (in der Spezifikation nicht festgelegt).
 */
class NumberMasterGame : TrainingGame<NumberMasterState> {
    override val id: String = "B9"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true

    override fun start(settings: GameSettings, random: Random) = NumberMasterState()

    override fun targets(state: NumberMasterState): List<String> = listOf(label(state.currentTarget))

    override fun categoryOptions(state: NumberMasterState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: NumberMasterState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: NumberMasterState, input: VisitInput): GameStep<NumberMasterState> {
        require(input is VisitInput.Categories) { "B9 erwartet eine Einordnung je Dart, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.values.size == DARTS_PER_VISIT) {
            "Diese Aufnahme hat $DARTS_PER_VISIT Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val delta = input.values.sumOf { if (it == HitCategory.Hit) 1 else -1 }
        val netAfter = state.net + delta
        val targetDone = netAfter >= NET_TARGET
        val target = state.currentTarget
        val next = state.copy(
            index = if (targetDone) state.index + 1 else state.index,
            net = if (targetDone) 0 else netAfter,
            dartsThrown = state.dartsThrown + DARTS_PER_VISIT,
        )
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

    override fun isFinished(state: NumberMasterState): Boolean = state.finished

    override fun progress(state: NumberMasterState) = GameProgress(
        value = state.dartsThrown,
        dartsThrown = state.dartsThrown,
        extra = "Net ${state.net} of $NET_TARGET",
    )

    override fun resultValue(state: NumberMasterState): Int = state.dartsThrown

    companion object {
        const val UNIT_DARTS = "darts"
        private const val DARTS_PER_VISIT = 3
        private const val NET_TARGET = 10

        /** 1 bis 20, zuletzt Bull (jede der beiden Bullflächen zählt als Treffer). */
        val SEQUENCE: List<Int> = (1..20).toList() + DartField.BULL_SEGMENT

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)

        private fun label(segment: Int): String = if (segment == DartField.BULL_SEGMENT) "Bull" else segment.toString()
    }
}
