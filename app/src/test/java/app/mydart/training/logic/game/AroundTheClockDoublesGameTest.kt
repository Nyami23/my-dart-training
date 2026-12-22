package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** C2 Around the Clock Doubles: D20 abwärts bis D1, dann Bull (docs/TRAINING_GAMES.md, C2). */
class AroundTheClockDoublesGameTest {

    private val game = AroundTheClockDoublesGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `fewer darts is better`() {
        assertTrue(game.lowerIsBetter)
    }

    @Test
    fun `a hit advances to the next double`() {
        var state = start()
        assertEquals("D20", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.OtherMiss, HitCategory.Hit, HitCategory.OtherMiss))).state
        assertEquals("D19", game.targets(state).single())
    }

    @Test
    fun `no hit repeats the same double`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("D20", game.targets(state).single())
        assertEquals(3, state.missesOnCurrent)
    }

    @Test
    fun `after 15 misses the double is marked missed and the session moves on`() {
        var state = start()
        repeat(4) {
            state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        }
        assertEquals(12, state.missesOnCurrent)
        assertEquals("D20", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("D19", game.targets(state).single())
        assertEquals(0, state.missesOnCurrent)
    }

    @Test
    fun `the sequence ends at bull`() {
        var state = start()
        repeat(21) {
            state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss))).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(63, game.resultValue(state))
    }
}
