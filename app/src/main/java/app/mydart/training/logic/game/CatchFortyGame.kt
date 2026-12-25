package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/**
 * Stand von F3: Restwerte 61 bis 100 der Reihe nach, ein Durchgang ist höchstens sechs Darts
 * (zwei Aufnahmen), danach geht es unabhängig vom Ergebnis zur nächsten Zahl (docs/TRAINING_GAMES.md, F3).
 */
data class CatchFortyState(
    val roundIndex: Int = 0,
    val rest: Int = START_VALUE,
    val dartsThisRound: Int = 0,
    val totalDarts: Int = 0,
    val totalPoints: Int = 0,
) {
    val finished: Boolean get() = roundIndex >= ROUNDS

    companion object {
        const val START_VALUE = 61
        const val ROUNDS = 40
        const val DARTS_PER_ROUND = 6
    }
}

/**
 * F3 Catch 40: 40 Restwerte von 61 bis 100, Punkte nach Zahl der benötigten Darts
 * (docs/TRAINING_GAMES.md, F3: zwei Darts 3 Punkte, drei 2, vier bis sechs 1, Fehlschlag 0).
 *
 * 99 lässt sich mit zwei Darts nie auschecken (docs/TRAINING_GAMES.md), deshalb sind höchstens
 * 119 von 120 möglichen Punkten erreichbar. Das prüft die bestehende Checkout-Feststellbarkeit
 * ([X01Rules]) automatisch mit, ohne dass dieses Modul einen Sonderfall für 99 braucht.
 */
class CatchFortyGame : TrainingGame<CatchFortyState> {
    override val id: String = "F3"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_POINTS
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): CatchFortyState = CatchFortyState()

    override fun targets(state: CatchFortyState): List<String> = emptyList()

    override fun dartsInNextVisit(state: CatchFortyState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: CatchFortyState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, RULE)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: CatchFortyState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, RULE)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: CatchFortyState, input: VisitInput): GameStep<CatchFortyState> {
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

            else -> throw IllegalArgumentException("F3 erwartet einen Gesamtscore oder Bust, nicht $input")
        }

        val dartsThisRound = state.dartsThisRound + darts
        val checkedOut = !bust && restAfter == 0
        val roundEnds = checkedOut || dartsThisRound >= CatchFortyState.DARTS_PER_ROUND
        val points = if (checkedOut) pointsFor(dartsThisRound) else 0

        val next = if (roundEnds) {
            val newIndex = state.roundIndex + 1
            state.copy(
                roundIndex = newIndex,
                rest = CatchFortyState.START_VALUE + newIndex,
                dartsThisRound = 0,
                totalDarts = state.totalDarts + dartsThisRound,
                totalPoints = state.totalPoints + points,
            )
        } else {
            state.copy(rest = restAfter, dartsThisRound = dartsThisRound)
        }
        val visit = RecordedVisit(
            value = points,
            dartsThrown = darts,
            dartsCounted = darts,
            restBefore = state.rest,
            restAfter = restAfter,
            bust = bust,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: CatchFortyState): Boolean = state.finished

    override fun progress(state: CatchFortyState) = GameProgress(
        value = state.totalPoints,
        dartsThrown = state.totalDarts + state.dartsThisRound,
        rest = state.rest,
        extra = "Durchgang ${(state.roundIndex + 1).coerceAtMost(CatchFortyState.ROUNDS)} von ${CatchFortyState.ROUNDS}",
    )

    override fun resultValue(state: CatchFortyState): Int = state.totalPoints

    companion object {
        const val UNIT_POINTS = "points"
        private val RULE = FinishRule.DoubleOut

        /** Punkte nach Zahl der Darts bis zum Checkout (docs/TRAINING_GAMES.md, F3). */
        fun pointsFor(darts: Int): Int = when (darts) {
            2 -> 3
            3 -> 2
            in 4..6 -> 1
            else -> 0
        }
    }
}
