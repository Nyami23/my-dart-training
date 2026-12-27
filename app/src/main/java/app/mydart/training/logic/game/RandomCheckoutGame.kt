package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/**
 * Stand von F8: 20 zufällige Reste aus [RANGE_START]–[RANGE_END], je ein Durchgang mit höchstens
 * [MAX_DARTS] Darts, mehrere Aufnahmen zu je drei Darts gebündelt.
 */
data class RandomCheckoutState(
    val values: List<Int>,
    val roundIndex: Int = 0,
    val rest: Int,
    val dartsThisRound: Int = 0,
    val totalDarts: Int = 0,
    val checkouts: Int = 0,
) {
    val finished: Boolean get() = roundIndex >= values.size
}

/**
 * F8 Random Checkout: 20 zufällige Reste aus 61–170, je Durchgang höchstens neun Darts
 * (docs/TRAINING_GAMES.md, F8).
 *
 * Keine eigene Lösbarkeitsprüfung nötig: Mit neun statt drei Darts (mehrere Aufnahmen) ist jeder
 * Rest in diesem Bereich auscheckbar, auch die sieben mit genau drei Darts unlösbaren Bogey
 * Numbers – ein zusätzlicher Dart reicht, um davor auf einen gewöhnlichen Rest zu stellen
 * (docs/architecture.md, "0.5.3 · Finishvarianten").
 */
class RandomCheckoutGame : TrainingGame<RandomCheckoutState> {
    override val id: String = "F8"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_CHECKOUTS
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): RandomCheckoutState {
        val values = (RANGE_START..RANGE_END).shuffled(random).take(ROUNDS)
        return RandomCheckoutState(values = values, rest = values.first())
    }

    override fun targets(state: RandomCheckoutState): List<String> = emptyList()

    override fun dartsInNextVisit(state: RandomCheckoutState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: RandomCheckoutState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, RULE)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: RandomCheckoutState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, RULE)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: RandomCheckoutState, input: VisitInput): GameStep<RandomCheckoutState> {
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

            else -> throw IllegalArgumentException("F8 erwartet einen Gesamtscore oder Bust, nicht $input")
        }

        val dartsThisRound = state.dartsThisRound + darts
        val checkedOut = !bust && restAfter == 0
        val roundEnds = checkedOut || dartsThisRound >= MAX_DARTS

        val next = if (roundEnds) {
            val newIndex = state.roundIndex + 1
            state.copy(
                roundIndex = newIndex,
                rest = state.values.getOrElse(newIndex) { state.rest },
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

    override fun isFinished(state: RandomCheckoutState): Boolean = state.finished

    override fun progress(state: RandomCheckoutState) = GameProgress(
        value = state.checkouts,
        dartsThrown = state.totalDarts + state.dartsThisRound,
        rest = if (state.finished) null else state.rest,
        extra = "Durchgang ${(state.roundIndex + 1).coerceAtMost(state.values.size)} von ${state.values.size}",
    )

    override fun resultValue(state: RandomCheckoutState): Int = state.checkouts

    companion object {
        const val UNIT_CHECKOUTS = "checkouts"
        const val RANGE_START = 61
        const val RANGE_END = 170
        const val ROUNDS = 20
        const val MAX_DARTS = 9
        private val RULE = FinishRule.DoubleOut
    }
}
