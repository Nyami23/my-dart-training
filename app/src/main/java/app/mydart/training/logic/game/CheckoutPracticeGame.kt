package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/** Stand von F1: Checkout-Versuch aus [startRest], [checkouts] zählt die erfolgreichen Versuche. */
data class CheckoutPracticeState(
    val startRest: Int,
    val plannedDarts: Int,
    val rest: Int,
    val dartsThrown: Int = 0,
    val checkouts: Int = 0,
) {
    val finished: Boolean get() = dartsThrown >= plannedDarts
}

/**
 * F1 121 Checkout: aus dem Startrest immer wieder auschecken, solange das Dartbudget reicht
 * (docs/TRAINING_GAMES.md, F1). Nach jedem Checkout beginnt ein neuer Versuch beim Startrest,
 * gewertet wird die Zahl erfolgreicher Checkouts. Double Out gilt wie bei allen F-Übungen außer
 * A6 (docs/TRAINING_GAMES.md, "Gemeinsame Checkoutregeln").
 *
 * Vorschlag: "Dartbudget nach Schwierigkeit" und "Zeitlimit oder unbegrenzt" realisiert die App
 * wie jede andere Übung über [GameSettings.plannedDarts] bzw. [GameSettings.timeLimitSeconds] als
 * festen Katalogwert, da es noch keine Oberfläche für Schwierigkeitsstufen gibt
 * (docs/architecture.md, "0.5.1 · Kategorie F Teil 1").
 */
class CheckoutPracticeGame : TrainingGame<CheckoutPracticeState> {
    override val id: String = "F1"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_CHECKOUTS
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): CheckoutPracticeState {
        val rest = settings.startRest ?: DEFAULT_START_REST
        val plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS
        return CheckoutPracticeState(startRest = rest, plannedDarts = plannedDarts, rest = rest)
    }

    override fun targets(state: CheckoutPracticeState): List<String> = emptyList()

    override fun dartsInNextVisit(state: CheckoutPracticeState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: CheckoutPracticeState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, RULE)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: CheckoutPracticeState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, RULE)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: CheckoutPracticeState, input: VisitInput): GameStep<CheckoutPracticeState> {
        require(!state.finished) { "Die Übung ist bereits beendet" }
        return when (input) {
            is VisitInput.Total -> {
                val check = X01Rules.checkTotal(state.rest, input.score, RULE)
                check as? TotalCheck.Accepted ?: throw IllegalArgumentException(
                    "Ungültiger Score ${input.score} bei Rest ${state.rest}: ${(check as TotalCheck.Rejected).reason}",
                )
                val darts = input.darts.coerceIn(1, ScoreRules.DARTS_PER_VISIT)
                val checkedOut = check.visit.outcome == VisitOutcome.Checkout
                val next = state.copy(
                    rest = if (checkedOut) state.startRest else check.visit.restAfter,
                    dartsThrown = state.dartsThrown + darts,
                    checkouts = state.checkouts + if (checkedOut) 1 else 0,
                )
                val visit = RecordedVisit(
                    value = if (checkedOut) 1 else 0,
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
                val next = state.copy(dartsThrown = state.dartsThrown + darts)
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

            else -> throw IllegalArgumentException("F1 erwartet einen Gesamtscore oder Bust, nicht $input")
        }
    }

    override fun isFinished(state: CheckoutPracticeState): Boolean = state.finished

    override fun progress(state: CheckoutPracticeState) = GameProgress(
        value = state.checkouts,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
        rest = state.rest,
    )

    override fun resultValue(state: CheckoutPracticeState): Int = state.checkouts

    companion object {
        const val UNIT_CHECKOUTS = "checkouts"
        const val DEFAULT_START_REST = 121
        const val DEFAULT_PLANNED_DARTS = 60
        private val RULE = FinishRule.DoubleOut
    }
}
