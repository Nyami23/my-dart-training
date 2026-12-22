package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** C7 Doubles Lock: drei Treffer über beliebig viele Aufnahmen sammeln (docs/TRAINING_GAMES.md, C7). */
class DoublesLockGameTest {

    private val game = DoublesLockGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `fewer darts is better`() {
        assertTrue(game.lowerIsBetter)
    }

    @Test
    fun `hits accumulate across visits until three are reached`() {
        var state = start()
        assertEquals("D1", game.targets(state).single())
        state = game.apply(state, VisitInput.Hits(2, 3)).state
        assertEquals("D1", game.targets(state).single())
        assertEquals(2, state.hitsOnCurrent)
        state = game.apply(state, VisitInput.Hits(1, 3)).state
        assertEquals("D2", game.targets(state).single())
        assertEquals(0, state.hitsOnCurrent)
    }

    @Test
    fun `three hits in one visit lock the double immediately`() {
        var state = start()
        state = game.apply(state, VisitInput.Hits(3, 3)).state
        assertEquals("D2", game.targets(state).single())
    }

    @Test
    fun `the sequence ends after bull and counts the total darts`() {
        var state = start()
        repeat(21) { state = game.apply(state, VisitInput.Hits(3, 3)).state }
        assertTrue(game.isFinished(state))
        assertEquals(63, game.resultValue(state))
    }
}
