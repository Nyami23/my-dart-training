package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** C1 Bob's 27: Score ab 27, Ziel wandert über D1 bis D20 dann Bull (docs/TRAINING_GAMES.md, C1). */
class BobsTwentySevenGameTest {

    private val game = BobsTwentySevenGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `hits add the double value that many times`() {
        var state = start()
        assertEquals("D1", game.targets(state).single())
        state = game.apply(state, VisitInput.Hits(2, 3)).state
        assertEquals(27 + 2 * 2, state.score)
        assertEquals("D2", game.targets(state).single())
    }

    @Test
    fun `no hit subtracts the double value once`() {
        var state = start()
        state = game.apply(state, VisitInput.Hits(0, 3)).state
        assertEquals(27 - 2, state.score)
    }

    @Test
    fun `falling below zero ends the session`() {
        // 27 minus die Doppelwerte von D1 bis D5 (2+4+6+8+10=30) wird negativ.
        var state = start()
        repeat(5) { state = game.apply(state, VisitInput.Hits(0, 3)).state }
        assertTrue(state.score < 0)
        assertTrue(state.eliminated)
        assertTrue(game.isFinished(state))
    }

    @Test
    fun `the last target is bull`() {
        var state = start()
        repeat(20) { state = game.apply(state, VisitInput.Hits(1, 3)).state }
        assertEquals("Bull", game.targets(state).single())
        state = game.apply(state, VisitInput.Hits(1, 3)).state
        assertTrue(game.isFinished(state))
        assertEquals(game.resultValue(state), state.score)
    }
}
