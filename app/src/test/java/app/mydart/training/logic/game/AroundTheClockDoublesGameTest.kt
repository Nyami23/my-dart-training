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

    // --- Modus "Fortlaufend" ----------------------------------------------------------------

    private fun startContinuous() = game.start(GameSettings(extras = "advance=hit"), Random(0))

    @Test
    fun `continuous mode advances the target within the same visit`() {
        var state = startContinuous()
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss))).state
        assertEquals("D18", game.targets(state).single())
        assertEquals(1, state.missesOnCurrent)
    }

    @Test
    fun `continuous mode caps misses per target, not per visit`() {
        // 14 Fehlwuerfe auf D20 schon verbucht, einer fehlt zum Deckel.
        val state = AroundTheClockDoublesState(missesOnCurrent = 14, advanceMode = AroundTheClockAdvance.PerHit)
        val step = game.apply(state, VisitInput.Categories(listOf(HitCategory.OtherMiss, HitCategory.Hit, HitCategory.OtherMiss)))
        // Dart 1 loest den Deckel aus (15. Fehlwurf) und schaltet auf D19 weiter, das Dart 2 trifft.
        assertEquals("D18", game.targets(step.state).single())
        assertEquals(1, step.state.missesOnCurrent)
        assertEquals(listOf("D20", "D19", "D18"), step.visit.darts.map { "D${it.targetSegment}" })
    }
}
