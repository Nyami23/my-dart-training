package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F1 121 Checkout: aus dem Startrest immer wieder auschecken (docs/TRAINING_GAMES.md, F1). */
class CheckoutPracticeGameTest {

    private val game = CheckoutPracticeGame()

    private fun start(startRest: Int = 40, plannedDarts: Int = 100) =
        game.start(GameSettings(startRest = startRest, plannedDarts = plannedDarts), Random(0))

    @Test
    fun `defaults are 121 as start rest and 60 darts budget`() {
        val state = game.start(GameSettings(), Random(0))
        assertEquals(CheckoutPracticeGame.DEFAULT_START_REST, state.startRest)
        assertEquals(CheckoutPracticeGame.DEFAULT_PLANNED_DARTS, state.plannedDarts)
    }

    @Test
    fun `a checkout resets the rest and counts a checkout`() {
        val state = start(plannedDarts = 100)
        val step = game.apply(state, VisitInput.Total(40, 1))
        assertEquals(0, step.visit.restAfter)
        assertEquals(40, step.state.rest)
        assertEquals(1, step.state.checkouts)
        assertEquals(1, step.state.dartsThrown)
    }

    @Test
    fun `a bust keeps the rest and still counts darts toward the budget`() {
        var state = start(plannedDarts = 6)
        state = game.apply(state, VisitInput.Bust(3)).state
        assertEquals(40, state.rest)
        assertEquals(3, state.dartsThrown)
        assertFalse(game.isFinished(state))
        state = game.apply(state, VisitInput.Bust(3)).state
        assertTrue(game.isFinished(state))
        assertEquals(0, state.checkouts)
    }

    @Test
    fun `the result is the number of checkouts, a higher count is better`() {
        var state = start(plannedDarts = 6)
        state = game.apply(state, VisitInput.Total(40, 2)).state
        state = game.apply(state, VisitInput.Total(40, 2)).state
        assertFalse(game.isFinished(state))
        assertEquals(2, game.resultValue(state))
        state = game.apply(state, VisitInput.Total(40, 2)).state
        assertTrue(game.isFinished(state))
        assertEquals(3, game.resultValue(state))
        assertEquals(CheckoutPracticeGame.UNIT_CHECKOUTS, game.resultUnit)
        assertFalse(game.lowerIsBetter)
    }

    @Test
    fun `a score that would leave 1 is rejected`() {
        val state = start(startRest = 121)
        assertNull(game.validateTotal(state, 100))
        assertEquals(app.mydart.training.logic.RejectReason.LeavesOne, game.validateTotal(state, 120))
    }
}
