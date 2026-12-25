package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F2 170 Checkout: zehn Durchgänge mit höchstens neun Darts (docs/TRAINING_GAMES.md, F2). */
class CheckoutSprintGameTest {

    private val game = CheckoutSprintGame()

    private fun start(totalRounds: Int = 2, startRest: Int = 170) =
        game.start(GameSettings(startRest = startRest, plannedVisits = totalRounds), Random(0))

    @Test
    fun `a checkout ends the round early and only its own darts count`() {
        var state = start()
        state = game.apply(state, VisitInput.Total(60, 3)).state
        state = game.apply(state, VisitInput.Total(70, 3)).state
        assertTrue(game.totalFinishesWithCheckout(state, 40))
        state = game.apply(state, VisitInput.Total(40, 2)).state
        assertEquals(170, state.rest)
        assertEquals(1, state.roundsPlayed)
        assertEquals(8, state.totalDarts)
    }

    @Test
    fun `a round without a finish counts the full nine-dart budget`() {
        var state = start()
        state = game.apply(state, VisitInput.Total(1, 3)).state
        state = game.apply(state, VisitInput.Total(1, 3)).state
        state = game.apply(state, VisitInput.Total(1, 3)).state
        assertEquals(170, state.rest)
        assertEquals(1, state.roundsPlayed)
        assertEquals(9, state.totalDarts)
    }

    @Test
    fun `a bust still counts toward the nine-dart budget without ending the round early`() {
        var state = start()
        state = game.apply(state, VisitInput.Bust(3)).state
        assertEquals(170, state.rest)
        assertEquals(3, state.dartsThisRound)
        assertFalse(game.isFinished(state))
        state = game.apply(state, VisitInput.Bust(3)).state
        state = game.apply(state, VisitInput.Bust(3)).state
        assertEquals(1, state.roundsPlayed)
        assertEquals(9, state.totalDarts)
    }

    @Test
    fun `the result is the total darts across all rounds, fewer is better`() {
        var state = start(totalRounds = 1)
        state = game.apply(state, VisitInput.Total(170, 3)).state
        assertTrue(game.isFinished(state))
        assertEquals(3, game.resultValue(state))
        assertTrue(game.lowerIsBetter)
        assertEquals(CheckoutSprintGame.UNIT_DARTS, game.resultUnit)
    }
}
