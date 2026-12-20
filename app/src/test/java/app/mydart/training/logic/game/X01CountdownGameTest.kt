package app.mydart.training.logic.game

import app.mydart.training.logic.RejectReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** A6 3001 Scoring: von 3001 exakt auf null, weniger Darts ist besser (docs/TRAINING_GAMES.md, A6). */
class X01CountdownGameTest {

    private val game = X01CountdownGame()

    private fun start(startRest: Int = X01CountdownGame.DEFAULT_START_REST) =
        game.start(GameSettings(startRest = startRest, finishRule = "DoubleOut"), Random(0))

    @Test
    fun `fewer darts is better and bust is supported`() {
        assertTrue(game.lowerIsBetter)
        assertTrue(game.supportsBust)
    }

    @Test
    fun `a normal total reduces the rest and counts three darts`() {
        val step = game.apply(start(), VisitInput.Total(100, 3))
        assertEquals(2901, step.state.rest)
        assertEquals(3, step.state.totalDarts)
        assertFalse(step.state.finished)
    }

    @Test
    fun `a checkout finishes the exercise with the darts actually thrown`() {
        val state = start(startRest = 40)
        assertTrue(game.totalFinishesWithCheckout(state, 40))
        val step = game.apply(state, VisitInput.Total(40, 2))
        assertEquals(0, step.state.rest)
        assertTrue(step.state.finished)
        assertEquals(2, step.state.totalDarts)
        assertTrue(game.isFinished(step.state))
    }

    @Test
    fun `a score that leaves one is rejected`() {
        assertEquals(RejectReason.LeavesOne, game.validateTotal(start(startRest = 41), 40))
    }

    @Test
    fun `a bust is recorded without changing the rest`() {
        val state = start(startRest = 100)
        val step = game.apply(state, VisitInput.Bust(3))
        assertEquals(100, step.state.rest)
        assertEquals(3, step.state.totalDarts)
        assertTrue(step.visit.bust)
    }

    @Test
    fun `the result is the total number of darts thrown`() {
        var state = start(startRest = 40)
        state = game.apply(state, VisitInput.Total(40, 2)).state
        assertEquals(2, game.resultValue(state))
        assertEquals(X01CountdownGame.UNIT_DARTS, game.resultUnit)
    }
}
