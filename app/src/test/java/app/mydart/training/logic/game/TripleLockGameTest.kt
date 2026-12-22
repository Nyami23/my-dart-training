package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** D7 Triple Lock: fünf Treffer über beliebig viele Aufnahmen sammeln (docs/TRAINING_GAMES.md, D7). */
class TripleLockGameTest {

    private val game = TripleLockGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `fewer darts is better`() {
        assertTrue(game.lowerIsBetter)
    }

    @Test
    fun `hits accumulate across visits until five are reached`() {
        var state = start()
        assertEquals("T20", game.targets(state).single())
        state = game.apply(state, VisitInput.Hits(2, 3)).state
        assertEquals("T20", game.targets(state).single())
        assertEquals(2, state.hitsOnCurrent)
        state = game.apply(state, VisitInput.Hits(3, 3)).state
        assertEquals("T19", game.targets(state).single())
        assertEquals(0, state.hitsOnCurrent)
    }

    @Test
    fun `three hits in one visit do not yet lock the triple`() {
        var state = start()
        state = game.apply(state, VisitInput.Hits(3, 3)).state
        assertEquals("T20", game.targets(state).single())
        assertEquals(3, state.hitsOnCurrent)
    }

    @Test
    fun `the sequence ends after T10, no bull, and counts the total darts`() {
        // Fuenf Treffer sind mit hoechstens drei Darts je Aufnahme nie in einer einzigen Aufnahme
        // erreichbar, darum zwei Aufnahmen je Ziel (3 + 2 Treffer).
        var state = start()
        repeat(11) {
            state = game.apply(state, VisitInput.Hits(3, 3)).state
            state = game.apply(state, VisitInput.Hits(2, 3)).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(66, game.resultValue(state))
    }
}
