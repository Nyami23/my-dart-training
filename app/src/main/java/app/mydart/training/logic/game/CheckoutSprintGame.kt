package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/**
 * Stand von F2: ein Durchgang ist höchstens neun Darts (drei Aufnahmen) aus [startRest], er endet
 * sofort bei Checkout, sonst nach drei Aufnahmen ohne Finish (docs/TRAINING_GAMES.md, F2).
 */
data class CheckoutSprintState(
    val startRest: Int,
    val totalRounds: Int,
    val rest: Int,
    val dartsThisRound: Int = 0,
    val roundsPlayed: Int = 0,
    val totalDarts: Int = 0,
) {
    val finished: Boolean get() = roundsPlayed >= totalRounds
}

/**
 * F2 170 Checkout: zehn Durchgänge mit höchstens neun Darts aus 170 (docs/TRAINING_GAMES.md, F2).
 * Gewertet wird die Gesamtzahl tatsächlich geworfener Darts über alle Durchgänge, weniger ist
 * besser. Ohne Finish nach neun Darts zählt der Durchgang mit dem vollen Budget, ohne Zusatzpunkte.
 */
class CheckoutSprintGame : TrainingGame<CheckoutSprintState> {
    override val id: String = "F2"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): CheckoutSprintState {
        val rest = settings.startRest ?: DEFAULT_START_REST
        val rounds = settings.plannedVisits ?: DEFAULT_ROUNDS
        return CheckoutSprintState(startRest = rest, totalRounds = rounds, rest = rest)
    }

    override fun targets(state: CheckoutSprintState): List<String> = emptyList()

    override fun dartsInNextVisit(state: CheckoutSprintState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: CheckoutSprintState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, RULE)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: CheckoutSprintState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, RULE)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: CheckoutSprintState, input: VisitInput): GameStep<CheckoutSprintState> {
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

            else -> throw IllegalArgumentException("F2 erwartet einen Gesamtscore oder Bust, nicht $input")
        }

        val dartsThisRound = state.dartsThisRound + darts
        val checkedOut = !bust && restAfter == 0
        val roundEnds = checkedOut || dartsThisRound >= MAX_DARTS_PER_ROUND

        val next = if (roundEnds) {
            state.copy(
                rest = state.startRest,
                dartsThisRound = 0,
                roundsPlayed = state.roundsPlayed + 1,
                totalDarts = state.totalDarts + dartsThisRound,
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

    override fun isFinished(state: CheckoutSprintState): Boolean = state.finished

    override fun progress(state: CheckoutSprintState) = GameProgress(
        value = state.totalDarts + state.dartsThisRound,
        dartsThrown = state.totalDarts + state.dartsThisRound,
        rest = state.rest,
        extra = "Durchgang ${(state.roundsPlayed + 1).coerceAtMost(state.totalRounds)} von ${state.totalRounds}",
    )

    override fun resultValue(state: CheckoutSprintState): Int = state.totalDarts

    companion object {
        const val UNIT_DARTS = "darts"
        const val DEFAULT_START_REST = 170
        const val DEFAULT_ROUNDS = 10
        const val MAX_DARTS_PER_ROUND = 9
        private val RULE = FinishRule.DoubleOut
    }
}
