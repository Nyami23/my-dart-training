package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** C10 3 Darts Doubles: nur statistische Auswertung (docs/TRAINING_GAMES.md, C10). */
class DoublesTourGameTest {

    private val game = DoublesTourGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `the target always moves on, regardless of hits`() {
        var state = start()
        assertEquals("D1", game.targets(state).single())
        state = game.apply(state, VisitInput.Hits(0, 3)).state
        assertEquals("D2", game.targets(state).single())
    }

    @Test
    fun `hits accumulate over the whole tour`() {
        var state = start()
        state = game.apply(state, VisitInput.Hits(2, 3)).state
        state = game.apply(state, VisitInput.Hits(1, 3)).state
        assertEquals(3, state.totalHits)
    }

    @Test
    fun `the tour ends after bull with 21 times three darts`() {
        var state = start()
        repeat(21) { state = game.apply(state, VisitInput.Hits(1, 3)).state }
        assertTrue(game.isFinished(state))
        assertEquals(63, state.dartsThrown)
        assertEquals(21, game.resultValue(state))
    }
}
