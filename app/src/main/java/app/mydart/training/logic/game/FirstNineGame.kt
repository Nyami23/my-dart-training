package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/**
 * Stand von A11: Ein Durchgang ist genau neun Darts (drei Aufnahmen) aus 501, danach wird
 * zurückgesetzt, egal wie weit der Rest gekommen ist (docs/TRAINING_GAMES.md, A11).
 */
data class FirstNineState(
    val startRest: Int,
    val rule: FinishRule,
    val totalRounds: Int,
    /** Abgeschlossene Durchgänge, bereits aufsummierte Punkte je Durchgang. */
    val roundTotals: List<Int> = emptyList(),
    val rest: Int,
    val dartsThisRound: Int = 0,
    val pointsThisRound: Int = 0,
) {
    val round: Int get() = roundTotals.size
    val finished: Boolean get() = round >= totalRounds
}

/**
 * A11 First 9: zehnmal 501, gewertet werden nur die ersten neun Darts je Durchgang
 * (docs/TRAINING_GAMES.md, A11). Ein Checkout innerhalb der neun Darts beendet den Durchgang
 * sofort; sonst endet er nach drei Aufnahmen, auch mitten im Rest.
 */
class FirstNineGame : TrainingGame<FirstNineState> {
    override val id: String = "A11"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_POINTS
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): FirstNineState {
        val rest = settings.startRest ?: DEFAULT_START_REST
        val rounds = (settings.plannedVisits ?: DEFAULT_PLANNED_VISITS) / VISITS_PER_ROUND
        val rule = settings.finishRule?.let(FinishRule::valueOf) ?: FinishRule.DoubleOut
        return FirstNineState(startRest = rest, rule = rule, totalRounds = rounds, rest = rest)
    }

    override fun targets(state: FirstNineState): List<String> = emptyList()

    override fun dartsInNextVisit(state: FirstNineState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: FirstNineState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, state.rule)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: FirstNineState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, state.rule)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: FirstNineState, input: VisitInput): GameStep<FirstNineState> {
        require(!state.finished) { "Die Übung ist bereits beendet" }
        val (score, restAfter, darts, bust) = when (input) {
            is VisitInput.Total -> {
                val check = X01Rules.checkTotal(state.rest, input.score, state.rule)
                check as? TotalCheck.Accepted ?: throw IllegalArgumentException(
                    "Ungültiger Score ${input.score} bei Rest ${state.rest}: ${(check as TotalCheck.Rejected).reason}",
                )
                VisitResult(check.visit.score, check.visit.restAfter, input.darts.coerceIn(1, ScoreRules.DARTS_PER_VISIT), false)
            }

            is VisitInput.Bust ->
                VisitResult(0, state.rest, input.darts.coerceIn(1, ScoreRules.DARTS_PER_VISIT), true)

            else -> throw IllegalArgumentException("A11 erwartet einen Gesamtscore oder Bust, nicht $input")
        }.let { VisitResult(it.score, it.restAfter, it.darts, it.bust) }

        val dartsThisRound = state.dartsThisRound + darts
        val pointsThisRound = state.pointsThisRound + score
        val checkedOut = !bust && restAfter == 0
        val roundEnds = checkedOut || dartsThisRound >= DARTS_PER_ROUND

        val next = if (roundEnds) {
            state.copy(
                roundTotals = state.roundTotals + pointsThisRound,
                rest = state.startRest,
                dartsThisRound = 0,
                pointsThisRound = 0,
            )
        } else {
            state.copy(rest = restAfter, dartsThisRound = dartsThisRound, pointsThisRound = pointsThisRound)
        }
        val visit = RecordedVisit(
            value = score,
            dartsThrown = darts,
            dartsCounted = darts,
            restBefore = state.rest,
            restAfter = if (roundEnds) state.startRest else restAfter,
            bust = bust,
        )
        return GameStep(next, visit)
    }

    private data class VisitResult(val score: Int, val restAfter: Int, val darts: Int, val bust: Boolean)

    override fun isFinished(state: FirstNineState): Boolean = state.finished

    override fun progress(state: FirstNineState) = GameProgress(
        value = state.roundTotals.sum() + state.pointsThisRound,
        dartsThrown = state.round * DARTS_PER_ROUND + state.dartsThisRound,
        plannedDarts = state.totalRounds * DARTS_PER_ROUND,
        rest = state.rest,
        extra = "Round ${(state.round + 1).coerceAtMost(state.totalRounds)} of ${state.totalRounds}",
    )

    override fun resultValue(state: FirstNineState): Int = state.roundTotals.sum()

    companion object {
        const val UNIT_POINTS = "points"
        const val DEFAULT_START_REST = 501
        const val VISITS_PER_ROUND = 3
        const val DARTS_PER_ROUND = VISITS_PER_ROUND * ScoreRules.DARTS_PER_VISIT
        const val DEFAULT_PLANNED_VISITS = 30
    }
}
