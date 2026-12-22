package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** C11 Double Pressure: feste Leiter, ein Treffer bringt weiter, sonst zurück (docs/TRAINING_GAMES.md, C11). */
class DoublePressureGameTest {

    private val game = DoublePressureGame()

    private fun start(settings: GameSettings = GameSettings()) = game.start(settings, Random(0))

    @Test
    fun `defaults to the three level ladder D20 D16 D10`() {
        val state = start()
        assertEquals(listOf(20, 16, 10), state.ladder)
        assertEquals("20", game.targets(state).single())
    }

    @Test
    fun `a hit moves one level up`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss))).state
        assertEquals("16", game.targets(state).single())
    }

    @Test
    fun `a miss moves one level back down to the start`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss))).state
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("20", game.targets(state).single())
    }

    @Test
    fun `clearing the whole ladder ends the session as a success`() {
        var state = start()
        repeat(3) {
            state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss))).state
        }
        assertTrue(state.success)
        assertTrue(game.isFinished(state))
    }

    @Test
    fun `the session ends after 99 darts without success`() {
        var state = start()
        repeat(33) { state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state }
        assertFalse(state.success)
        assertTrue(game.isFinished(state))
        assertEquals(99, game.resultValue(state))
    }
}
