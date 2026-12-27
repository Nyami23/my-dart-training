package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/** Stand von F14: eigene Liste von Resten, 20 Durchgänge mit höchstens sechs Darts. */
data class FavouriteFinishesState(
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
 * F14 Lieblingsfinishes: eine eigene Liste von Resten, fest oder zufällig auf 20 Durchgänge
 * verteilt, je höchstens sechs Darts (docs/TRAINING_GAMES.md, F14).
 *
 * Vorschlag: Die Spezifikation erlaubt mehrere benannte Listen, diese Version kennt wie C5
 * ([FavouriteDoublesGame]) erst eine einzelne Liste über [GameSettings.extras]
 * (Schlüssel [FINISHES_KEY], kommagetrennt); mehrere benannte Listen bräuchten eine eigene
 * Verwaltungsoberfläche und sind ein möglicher späterer Ausbau (docs/architecture.md,
 * "0.5.3 · Finishvarianten"). Werte außerhalb 2–170 werden beim Einlesen verworfen, da sie nie
 * auscheckbar wären.
 */
class FavouriteFinishesGame : TrainingGame<FavouriteFinishesState> {
    override val id: String = "F14"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_CHECKOUTS
    override val supportsBust: Boolean = true

    override fun start(settings: GameSettings, random: Random): FavouriteFinishesState {
        val list = settings.extra(FINISHES_KEY)
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.filter { it in MIN_REST..MAX_REST }
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_FINISHES
        val randomOrder = settings.extra(ORDER_KEY) == ORDER_RANDOM
        val values = if (randomOrder) List(ROUNDS) { list.random(random) } else List(ROUNDS) { list[it % list.size] }
        return FavouriteFinishesState(values = values, rest = values.first())
    }

    override fun targets(state: FavouriteFinishesState): List<String> = emptyList()

    override fun dartsInNextVisit(state: FavouriteFinishesState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: FavouriteFinishesState, total: Int): RejectReason? =
        when (val check = X01Rules.checkTotal(state.rest, total, RULE)) {
            is TotalCheck.Accepted -> null
            is TotalCheck.Rejected -> check.reason
        }

    override fun totalFinishesWithCheckout(state: FavouriteFinishesState, total: Int): Boolean {
        val check = X01Rules.checkTotal(state.rest, total, RULE)
        return check is TotalCheck.Accepted && check.visit.outcome == VisitOutcome.Checkout
    }

    override fun apply(state: FavouriteFinishesState, input: VisitInput): GameStep<FavouriteFinishesState> {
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

            else -> throw IllegalArgumentException("F14 erwartet einen Gesamtscore oder Bust, nicht $input")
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

    override fun isFinished(state: FavouriteFinishesState): Boolean = state.finished

    override fun progress(state: FavouriteFinishesState) = GameProgress(
        value = state.checkouts,
        dartsThrown = state.totalDarts + state.dartsThisRound,
        rest = if (state.finished) null else state.rest,
        extra = "Durchgang ${(state.roundIndex + 1).coerceAtMost(state.values.size)} von ${state.values.size}",
    )

    override fun resultValue(state: FavouriteFinishesState): Int = state.checkouts

    companion object {
        const val UNIT_CHECKOUTS = "checkouts"
        const val FINISHES_KEY = "finishes"
        const val ORDER_KEY = "order"
        const val ORDER_FIXED = "fixed"
        const val ORDER_RANDOM = "random"
        const val ROUNDS = 20
        const val MAX_DARTS = 6
        const val MIN_REST = 2
        const val MAX_REST = 170
        private val RULE = FinishRule.DoubleOut

        /** Vorschlag: gängige Einsteiger-Finishes, bis eine eigene Liste gepflegt wurde. */
        val DEFAULT_FINISHES = listOf(40, 32, 24, 20, 16, 12)
    }
}
