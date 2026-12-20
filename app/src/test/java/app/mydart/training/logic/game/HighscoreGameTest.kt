package app.mydart.training.logic.game

import app.mydart.training.logic.RejectReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** A5 Highscore: 33 Aufnahmen Gesamtscore, höchste Summe gewinnt (docs/TRAINING_GAMES.md, A5). */
class HighscoreGameTest {

    private val game = HighscoreGame()

    private fun start(settings: GameSettings = GameSettings()) = game.start(settings, Random(0))

    @Test
    fun `the default length is 33 visits`() {
        assertEquals(33, start().plannedVisits)
    }

    @Test
    fun `a possible total is accepted and summed`() {
        assertNull(game.validateTotal(start(), 60))
        val step = game.apply(start(), VisitInput.Total(60, 3))
        assertEquals(60, step.visit.value)
        assertEquals(60, step.state.sum)
    }

    @Test
    fun `an impossible total is rejected`() {
        assertEquals(RejectReason.NotReachable, game.validateTotal(start(), 179))
    }

    @Test
    fun `the exercise ends after the planned number of visits`() {
        var state = start(GameSettings(plannedVisits = 2))
        state = game.apply(state, VisitInput.Total(60, 3)).state
        assertFalse(game.isFinished(state))
        state = game.apply(state, VisitInput.Total(40, 3)).state
        assertTrue(game.isFinished(state))
        assertEquals(100, game.resultValue(state))
        assertEquals(HighscoreGame.UNIT_POINTS, game.resultUnit)
    }
}
