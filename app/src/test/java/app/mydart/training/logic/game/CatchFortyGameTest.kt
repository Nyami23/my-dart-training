package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.ScoreRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F3 Catch 40: Restwerte 61 bis 100, Punkte nach Dartzahl bis zum Checkout (docs/TRAINING_GAMES.md, F3). */
class CatchFortyGameTest {

    private val game = CatchFortyGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `starts at rest 61`() {
        assertEquals(61, start().rest)
    }

    @Test
    fun `a checkout with two darts scores three points and moves to the next rest`() {
        val step = game.apply(start(), VisitInput.Total(61, 2))
        assertEquals(3, step.visit.value)
        assertEquals(62, step.state.rest)
        assertEquals(1, step.state.roundIndex)
        assertEquals(3, step.state.totalPoints)
    }

    @Test
    fun `a checkout with three darts scores two points`() {
        val step = game.apply(start(), VisitInput.Total(61, 3))
        assertEquals(2, step.visit.value)
    }

    @Test
    fun `a checkout spanning both visits scores one point`() {
        var state = start()
        state = game.apply(state, VisitInput.Total(1, 3)).state
        val step = game.apply(state, VisitInput.Total(60, 2))
        assertEquals(1, step.visit.value)
        assertEquals(1, step.state.totalPoints)
    }

    @Test
    fun `no finish within six darts scores zero and still moves on`() {
        var state = start()
        state = game.apply(state, VisitInput.Total(1, 3)).state
        state = game.apply(state, VisitInput.Total(1, 3)).state
        assertEquals(0, state.totalPoints)
        assertEquals(1, state.roundIndex)
        assertEquals(62, state.rest)
    }

    @Test
    fun `forty rounds finish the exercise`() {
        var state = start()
        repeat(40) {
            state = game.apply(state, VisitInput.Total(1, 3)).state
            state = game.apply(state, VisitInput.Total(1, 3)).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(40, state.roundIndex)
        assertEquals(0, game.resultValue(state))
        assertEquals(CatchFortyGame.UNIT_POINTS, game.resultUnit)
    }

    @Test
    fun `99 cannot be finished with two darts, matching the documented limit of 119 points`() {
        assertFalse(ScoreRules.canFinish(99, 2, FinishRule.DoubleOut))
        assertTrue(ScoreRules.canFinish(99, 3, FinishRule.DoubleOut))
    }
}
