package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/** Stand von A6: Rest zählt von [startRest] auf 0 herunter, [totalDarts] ist die Metrik. */
data class X01CountdownState(
    val startRest: Int,
    val rule: FinishRule,
    val rest: Int,
    val totalDarts: Int = 0,
    val finished: Boolean = false,
)

/**
 * A6 3001 Scoring: von 3001 exakt auf null, wahlweise Single Out oder Double Out
 * (docs/TRAINING_GAMES.md, A6). Gewertet wird die Gesamtzahl geworfener Darts, weniger ist besser.
 *
 * Jede Aufnahme ist als Gesamtscore normal drei Darts wert, außer der Checkout-Aufnahme: dort
 * fragt die Oberfläche die tatsächliche Dartzahl ab, denn ein Finish mit einem oder zwei Darts
 * braucht weniger als das volle Budget.
 */
class X01CountdownGame : TrainingGame<X01CountdownState> {
    override val id: String = "A6"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): X01CountdownState {
        val rest = settings.startRest ?: DEFAULT_START_REST
        val rule = settings.finishRule?.let(FinishRule::valueOf) ?: FinishRule.DoubleOut
        return X01CountdownState(startRest = rest, rule = rule, rest = rest)
    }

    override fun targets(state: X01CountdownState): List<String> = emptyList()

    override fun dartsInNextVisit(state: X01CountdownState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: X01CountdownState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, state.rule)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: X01CountdownState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, state.rule)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: X01CountdownState, input: VisitInput): GameStep<X01CountdownState> {
        require(!state.finished) { "Die Übung ist bereits beendet" }
        return when (input) {
            is VisitInput.Total -> {
                val check = X01Rules.checkTotal(state.rest, input.score, state.rule)
                check as? TotalCheck.Accepted ?: throw IllegalArgumentException(
                    "Ungültiger Score ${input.score} bei Rest ${state.rest}: ${(check as TotalCheck.Rejected).reason}",
                )
                val darts = input.darts.coerceIn(1, ScoreRules.DARTS_PER_VISIT)
                val finished = check.visit.outcome == VisitOutcome.Checkout
                val next = state.copy(
                    rest = check.visit.restAfter,
                    totalDarts = state.totalDarts + darts,
                    finished = finished,
                )
                val visit = RecordedVisit(
                    value = check.visit.score,
                    dartsThrown = darts,
                    dartsCounted = darts,
                    restBefore = check.visit.restBefore,
                    restAfter = check.visit.restAfter,
                    bust = false,
                )
                GameStep(next, visit)
            }

            is VisitInput.Bust -> {
                val darts = input.darts.coerceIn(1, ScoreRules.DARTS_PER_VISIT)
                val next = state.copy(totalDarts = state.totalDarts + darts)
                val visit = RecordedVisit(
                    value = 0,
                    dartsThrown = darts,
                    dartsCounted = darts,
                    restBefore = state.rest,
                    restAfter = state.rest,
                    bust = true,
                )
                GameStep(next, visit)
            }

            else -> throw IllegalArgumentException("A6 erwartet einen Gesamtscore oder Bust, nicht $input")
        }
    }

    override fun isFinished(state: X01CountdownState): Boolean = state.finished

    override fun progress(state: X01CountdownState) = GameProgress(
        value = state.totalDarts,
        dartsThrown = state.totalDarts,
        rest = state.rest,
    )

    override fun resultValue(state: X01CountdownState): Int = state.totalDarts

    companion object {
        const val UNIT_DARTS = "darts"
        const val DEFAULT_START_REST = 3001
    }
}
