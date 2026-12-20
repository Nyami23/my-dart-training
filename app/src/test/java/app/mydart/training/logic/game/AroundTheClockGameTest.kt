package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** B1 Around the Clock: 1 bis 20 dann Bull, weniger Darts ist besser (docs/TRAINING_GAMES.md, B1). */
class AroundTheClockGameTest {

    private val game = AroundTheClockGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `fewer darts is better`() {
        assertTrue(game.lowerIsBetter)
    }

    @Test
    fun `a hit advances to the next target`() {
        var state = start()
        assertEquals("1", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.OtherMiss, HitCategory.Hit, HitCategory.OtherMiss))).state
        assertEquals("2", game.targets(state).single())
        assertEquals(3, state.dartsThrown)
    }

    @Test
    fun `no hit repeats the same target`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("1", game.targets(state).single())
        assertEquals(3, state.dartsThrown)
    }

    @Test
    fun `the sequence ends at bull and the result is the total darts thrown`() {
        var state = start()
        repeat(21) {
            state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss))).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(63, game.resultValue(state))
        assertEquals(AroundTheClockGame.UNIT_DARTS, game.resultUnit)
    }
}
