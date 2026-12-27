package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/** Stand von F5: 20 zufällige, mit höchstens drei Darts lösbare Reste, ein Versuch je Rest. */
data class ThreeDartFinishesState(
    val values: List<Int>,
    val index: Int = 0,
    val dartsThrown: Int = 0,
    val checkouts: Int = 0,
) {
    val finished: Boolean get() = index >= values.size
    val rest: Int get() = values[index.coerceAtMost(values.lastIndex)]
}

/**
 * F5 3-Dart-Finishes: wie F4 ([TwoDartFinishesGame]), aber Reste aus 41–170 mit dem üblichen
 * Budget von drei Darts (docs/TRAINING_GAMES.md, F5). Ein Checkout mit weniger Darts zählt
 * ebenso als Erfolg, da das Budget nur eine Obergrenze ist.
 */
class ThreeDartFinishesGame : TrainingGame<ThreeDartFinishesState> {
    override val id: String = "F5"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_CHECKOUTS
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): ThreeDartFinishesState {
        val pool = (RANGE_START..RANGE_END).filter { ScoreRules.canFinish(it, MAX_DARTS, RULE) }
        val values = pool.shuffled(random).take(ROUNDS)
        return ThreeDartFinishesState(values = values)
    }

    override fun targets(state: ThreeDartFinishesState): List<String> = emptyList()

    override fun dartsInNextVisit(state: ThreeDartFinishesState): Int = if (state.finished) 0 else MAX_DARTS

    override fun validateTotal(state: ThreeDartFinishesState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, RULE, MAX_DARTS)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: ThreeDartFinishesState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, RULE, MAX_DARTS)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: ThreeDartFinishesState, input: VisitInput): GameStep<ThreeDartFinishesState> {
        require(!state.finished) { "Die Übung ist bereits beendet" }
        val (restAfter, darts, bust) = when (input) {
            is VisitInput.Total -> {
                val check = X01Rules.checkTotal(state.rest, input.score, RULE, MAX_DARTS)
                check as? TotalCheck.Accepted ?: throw IllegalArgumentException(
                    "Ungültiger Score ${input.score} bei Rest ${state.rest}: ${(check as TotalCheck.Rejected).reason}",
                )
                Triple(check.visit.restAfter, input.darts.coerceIn(1, MAX_DARTS), false)
            }

            is VisitInput.Bust -> Triple(state.rest, input.darts.coerceIn(1, MAX_DARTS), true)

            else -> throw IllegalArgumentException("F5 erwartet einen Gesamtscore oder Bust, nicht $input")
        }

        val checkedOut = !bust && restAfter == 0
        val next = state.copy(
            index = state.index + 1,
            dartsThrown = state.dartsThrown + darts,
            checkouts = state.checkouts + if (checkedOut) 1 else 0,
        )
        val visit = RecordedVisit(
            value = if (checkedOut) 1 else 0,
            dartsThrown = darts,
            dartsCounted = darts,
            restBefore = state.rest,
            restAfter = restAfter,
            bust = bust,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: ThreeDartFinishesState): Boolean = state.finished

    override fun progress(state: ThreeDartFinishesState) = GameProgress(
        value = state.checkouts,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.values.size * MAX_DARTS,
        rest = if (state.finished) null else state.rest,
        extra = "Aufgabe ${(state.index + 1).coerceAtMost(state.values.size)} von ${state.values.size}",
    )

    override fun resultValue(state: ThreeDartFinishesState): Int = state.checkouts

    companion object {
        const val UNIT_CHECKOUTS = "checkouts"
        const val RANGE_START = 41
        const val RANGE_END = 170
        const val ROUNDS = 20
        const val MAX_DARTS = ScoreRules.DARTS_PER_VISIT
        private val RULE = FinishRule.DoubleOut
    }
}
