package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/** Stand von F9: der Rest wandert nach Erfolg +5, nach Fehlschlag −1, begrenzt auf 2–170. */
data class CheckoutLadderState(
    val rest: Int,
    val roundsPlayed: Int = 0,
    val dartsThisRound: Int = 0,
    val totalDarts: Int = 0,
    val checkouts: Int = 0,
) {
    val finished: Boolean get() = roundsPlayed >= ROUNDS

    companion object {
        const val ROUNDS = 20
    }
}

/**
 * F9 Checkout Ladder: 20 Durchgänge mit höchstens sechs Darts, Start bei 61. Erfolg erhöht den
 * nächsten Rest um 5, Fehlschlag senkt ihn um 1, begrenzt auf 2–170 (docs/TRAINING_GAMES.md, F9).
 *
 * Keine eigene Lösbarkeitsprüfung nötig: Jeder Rest in 2–170 ist mit sechs Darts (zwei Aufnahmen)
 * auscheckbar, auch die mit genau drei Darts unlösbaren Bogey Numbers
 * (docs/architecture.md, "0.5.3 · Finishvarianten").
 */
class CheckoutLadderGame : TrainingGame<CheckoutLadderState> {
    override val id: String = "F9"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_CHECKOUTS
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): CheckoutLadderState =
        CheckoutLadderState(rest = START_REST)

    override fun targets(state: CheckoutLadderState): List<String> = emptyList()

    override fun dartsInNextVisit(state: CheckoutLadderState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: CheckoutLadderState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, RULE)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: CheckoutLadderState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, RULE)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: CheckoutLadderState, input: VisitInput): GameStep<CheckoutLadderState> {
        require(!state.finished) { "Die Übung ist bereits beendet" }
        val (restAfter, darts, bust) = when (input) {
            is VisitInput.Total -> {
                val check = X01Rules.checkTotal(state.rest, input.score, RULE)
                check as? TotalCheck.Accepted ?: throw IllegalArgumentException(
                    "Ungültiger Score ${input.score} bei Rest ${state.rest}: ${(check as TotalCheck.Rejected).reason}",
                )
                Triple(check.visit.restAfter, input.darts.coerceIn(1, ScoreRules.DARTS_PER_VISIT), false)
            }

            is VisitInput.Bust -> Triple(state.rest, input.darts.coerceIn(1, ScoreRules.DARTS_PER_VISIT), true)

            else -> throw IllegalArgumentException("F9 erwartet einen Gesamtscore oder Bust, nicht $input")
        }

        val dartsThisRound = state.dartsThisRound + darts
        val checkedOut = !bust && restAfter == 0
        val roundEnds = checkedOut || dartsThisRound >= MAX_DARTS_PER_ROUND

        val next = if (roundEnds) {
            val nextRest = (if (checkedOut) state.rest + 5 else state.rest - 1).coerceIn(MIN_REST, MAX_REST)
            state.copy(
                rest = nextRest,
                roundsPlayed = state.roundsPlayed + 1,
                dartsThisRound = 0,
                totalDarts = state.totalDarts + dartsThisRound,
                checkouts = state.checkouts + if (checkedOut) 1 else 0,
            )
        } else {
            state.copy(rest = restAfter, dartsThisRound = dartsThisRound)
        }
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

    override fun isFinished(state: CheckoutLadderState): Boolean = state.finished

    override fun progress(state: CheckoutLadderState) = GameProgress(
        value = state.checkouts,
        dartsThrown = state.totalDarts + state.dartsThisRound,
        rest = if (state.finished) null else state.rest,
        extra = "Durchgang ${(state.roundsPlayed + 1).coerceAtMost(CheckoutLadderState.ROUNDS)} von ${CheckoutLadderState.ROUNDS}",
    )

    override fun resultValue(state: CheckoutLadderState): Int = state.checkouts

    companion object {
        const val UNIT_CHECKOUTS = "checkouts"
        const val START_REST = 61
        const val MIN_REST = 2
        const val MAX_REST = 170
        const val MAX_DARTS_PER_ROUND = 6
        private val RULE = FinishRule.DoubleOut
    }
}
