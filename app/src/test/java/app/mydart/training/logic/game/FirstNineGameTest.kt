package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** A11 First 9: zehnmal 501, gewertet werden nur die ersten neun Darts (docs/TRAINING_GAMES.md, A11). */
class FirstNineGameTest {

    private val game = FirstNineGame()

    private fun start(plannedVisits: Int = 3, startRest: Int = 501) =
        game.start(GameSettings(startRest = startRest, plannedVisits = plannedVisits, finishRule = "DoubleOut"), Random(0))

    @Test
    fun `a round resets the rest after three visits`() {
        var state = start()
        state = game.apply(state, VisitInput.Total(180, 3)).state
        state = game.apply(state, VisitInput.Total(180, 3)).state
        assertEquals(141, state.rest)
        state = game.apply(state, VisitInput.Total(100, 3)).state
        assertEquals(501, state.rest)
        assertEquals(1, state.round)
        assertEquals(460, state.roundTotals.single())
    }

    @Test
    fun `a checkout with fewer than three darts ends the round early`() {
        var state = start(startRest = 170)
        state = game.apply(state, VisitInput.Total(60, 3)).state
        state = game.apply(state, VisitInput.Total(70, 3)).state
        assertTrue(game.totalFinishesWithCheckout(state, 40))
        state = game.apply(state, VisitInput.Total(40, 2)).state
        assertEquals(170, state.rest)
        assertEquals(1, state.round)
        assertEquals(170, state.roundTotals.single())
    }

    @Test
    fun `a checkout records the true rest of zero, not the reset rest of the next round`() {
        var state = start(startRest = 170)
        state = game.apply(state, VisitInput.Total(60, 3)).state
        state = game.apply(state, VisitInput.Total(70, 3)).state
        val step = game.apply(state, VisitInput.Total(40, 2))
        assertEquals(0, step.visit.restAfter)
    }

    @Test
    fun `a bust keeps the rest and still counts darts toward the round`() {
        var state = start(plannedVisits = 3)
        state = game.apply(state, VisitInput.Bust(3)).state
        state = game.apply(state, VisitInput.Bust(3)).state
        assertFalse(game.isFinished(state))
        state = game.apply(state, VisitInput.Bust(3)).state
        assertTrue(game.isFinished(state))
        assertEquals(0, state.roundTotals.single())
    }

    @Test
    fun `the result is the sum of all round totals`() {
        var state = start(plannedVisits = 3)
        repeat(3) { state = game.apply(state, VisitInput.Total(60, 3)).state }
        assertTrue(game.isFinished(state))
        assertEquals(180, game.resultValue(state))
        assertEquals(FirstNineGame.UNIT_POINTS, game.resultUnit)
    }
}
