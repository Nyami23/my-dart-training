package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/** Stand von F4: 20 zufällige, mit höchstens zwei Darts lösbare Reste, ein Versuch je Rest. */
data class TwoDartFinishesState(
    val values: List<Int>,
    val index: Int = 0,
    val dartsThrown: Int = 0,
    val checkouts: Int = 0,
) {
    val finished: Boolean get() = index >= values.size
    val rest: Int get() = values[index.coerceAtMost(values.lastIndex)]
}

/**
 * F4 2-Dart-Finishes: 20 zufällige Reste aus 41–110, die mit höchstens zwei Darts auscheckbar
 * sind, je ein Versuch mit höchstens zwei Darts (docs/TRAINING_GAMES.md, F4).
 *
 * Die Dartzahl von höchstens zwei statt der üblichen drei schließt mit drei Darts, aber nicht mit
 * zweien lösbare Reste wie 99 oder 105 automatisch aus – dafür reicht die vorhandene
 * [ScoreRules.canFinish] mit dem Budget 2, ein eigener Sonderfall für diese Werte ist nicht nötig.
 * Nach dem Versuch geht es unabhängig vom Ergebnis zum nächsten Rest, da das Budget dann
 * aufgebraucht ist (docs/architecture.md, "0.5.3 · Finishvarianten").
 */
class TwoDartFinishesGame : TrainingGame<TwoDartFinishesState> {
    override val id: String = "F4"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_CHECKOUTS
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): TwoDartFinishesState {
        val pool = (RANGE_START..RANGE_END).filter { ScoreRules.canFinish(it, MAX_DARTS, RULE) }
        val values = pool.shuffled(random).take(ROUNDS)
        return TwoDartFinishesState(values = values)
    }

    override fun targets(state: TwoDartFinishesState): List<String> = emptyList()

    override fun dartsInNextVisit(state: TwoDartFinishesState): Int = if (state.finished) 0 else MAX_DARTS

    override fun validateTotal(state: TwoDartFinishesState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, RULE, MAX_DARTS)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: TwoDartFinishesState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, RULE, MAX_DARTS)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: TwoDartFinishesState, input: VisitInput): GameStep<TwoDartFinishesState> {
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

            else -> throw IllegalArgumentException("F4 erwartet einen Gesamtscore oder Bust, nicht $input")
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

    override fun isFinished(state: TwoDartFinishesState): Boolean = state.finished

    override fun progress(state: TwoDartFinishesState) = GameProgress(
        value = state.checkouts,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.values.size * MAX_DARTS,
        rest = if (state.finished) null else state.rest,
        extra = "Aufgabe ${(state.index + 1).coerceAtMost(state.values.size)} von ${state.values.size}",
    )

    override fun resultValue(state: TwoDartFinishesState): Int = state.checkouts

    companion object {
        const val UNIT_CHECKOUTS = "checkouts"
        const val RANGE_START = 41
        const val RANGE_END = 110
        const val ROUNDS = 20
        const val MAX_DARTS = 2
        private val RULE = FinishRule.DoubleOut
    }
}
