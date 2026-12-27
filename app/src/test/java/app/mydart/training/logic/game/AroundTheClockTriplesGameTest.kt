package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** D1 Around the Clock Triples: T1 aufsteigend bis T20, kein Bull (docs/TRAINING_GAMES.md, D1). */
class AroundTheClockTriplesGameTest {

    private val game = AroundTheClockTriplesGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `fewer darts is better`() {
        assertTrue(game.lowerIsBetter)
    }

    @Test
    fun `a hit advances to the next triple`() {
        var state = start()
        assertEquals("T1", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.OtherMiss, HitCategory.Hit, HitCategory.OtherMiss))).state
        assertEquals("T2", game.targets(state).single())
    }

    @Test
    fun `no hit repeats the same triple`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("T1", game.targets(state).single())
        assertEquals(3, state.missesOnCurrent)
    }

    @Test
    fun `after 15 misses the triple is marked missed and the session moves on`() {
        var state = start()
        repeat(4) {
            state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        }
        assertEquals(12, state.missesOnCurrent)
        assertEquals("T1", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("T2", game.targets(state).single())
        assertEquals(0, state.missesOnCurrent)
    }

    @Test
    fun `the sequence ends at T20, no bull`() {
        var state = start()
        repeat(20) {
            state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss))).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(60, game.resultValue(state))
    }

    // --- Modus "Fortlaufend" ----------------------------------------------------------------

    @Test
    fun `continuous mode advances the target within the same visit`() {
        var state = game.start(GameSettings(extras = "advance=hit"), Random(0))
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss))).state
        assertEquals("T3", game.targets(state).single())
        assertEquals(1, state.missesOnCurrent)
    }
}
