package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** C9 Doppelketten: Kette sinkender Reste, Rest wird aus den Treffern neu berechnet (docs/TRAINING_GAMES.md, C9). */
class DoubleChainGameTest {

    private val game = DoubleChainGame()

    private fun start(settings: GameSettings = GameSettings()) = game.start(settings, Random(0))

    @Test
    fun `fewer darts is better`() {
        assertTrue(game.lowerIsBetter)
    }

    @Test
    fun `the default chain starts at 40 and repeats to 15 rounds`() {
        val state = start()
        assertEquals(15, state.chain.size)
        assertEquals(40, state.rest)
    }

    @Test
    fun `a checkout finishes the round and moves to the next rest`() {
        var state = start()
        // Rest 40: T20 (60) würde überwerfen, D20 (40) checkt direkt aus.
        state = game.apply(state, VisitInput.Fields(listOf(DartField.double(20), null, null))).state
        assertEquals(36, state.rest)
        assertEquals(1, state.roundIndex)
        assertEquals(1, state.dartsThrown)
    }

    @Test
    fun `at rest 32, single 7 leaves 25 as in the specification`() {
        val settings = GameSettings().withExtra(DoubleChainGame.CHAIN_KEY, "32")
        var state = game.start(settings, Random(0))
        state = game.apply(state, VisitInput.Fields(listOf(DartField.single(7), null, null))).state
        assertEquals(25, state.rest)
    }

    @Test
    fun `a bust keeps the rest of the current round unchanged`() {
        val settings = GameSettings().withExtra(DoubleChainGame.CHAIN_KEY, "32")
        var state = game.start(settings, Random(0))
        // Double Out bei Rest 1 wäre ein Bust: T19 (57) minus 56 bliebe 1, also schon vorher überworfen.
        state = game.apply(state, VisitInput.Fields(listOf(DartField.triple(19), DartField.single(6), null))).state
        assertEquals(32, state.rest)
    }

    @Test
    fun `a custom chain overrides the default`() {
        val settings = GameSettings().withExtra(DoubleChainGame.CHAIN_KEY, "20,16")
        var state = game.start(settings, Random(0))
        assertEquals(listOf(20, 16), state.chain)
        state = game.apply(state, VisitInput.Fields(listOf(DartField.double(10), null, null))).state
        assertEquals(16, state.rest)
        state = game.apply(state, VisitInput.Fields(listOf(DartField.double(8), null, null))).state
        assertTrue(game.isFinished(state))
        assertEquals(2, game.resultValue(state))
    }
}
