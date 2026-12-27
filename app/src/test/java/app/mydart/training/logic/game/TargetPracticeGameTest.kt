package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** A2: 99 Darts auf eine Zahl (docs/TRAINING_GAMES.md). */
class TargetPracticeGameTest {

    private val game = TargetPracticeGame("A2", 20)

    private fun start(settings: GameSettings = GameSettings()) = game.start(settings, Random(0))

    @Test
    fun `the default target is the one of the exercise`() {
        assertEquals(20, start().target)
        assertEquals(99, start().plannedDarts)
    }

    @Test
    fun `settings override the default target`() {
        assertEquals(7, start(GameSettings(target = 7)).target)
    }

    @Test
    fun `a visit holds three darts`() {
        assertEquals(3, game.dartsInNextVisit(start()))
    }

    @Test
    fun `only hits score, whatever the ring`() {
        val step = game.apply(
            start(),
            VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.LeftNeighbour, HitCategory.Hit)),
        )
        assertEquals(2, step.visit.value)
        assertEquals(2, step.state.hits)
        assertEquals(3, step.state.dartsThrown)
    }

    @Test
    fun `every dart is recorded with the target number`() {
        val step = game.apply(start(), VisitInput.Categories(List(3) { HitCategory.Hit }))
        assertEquals(listOf(0, 1, 2), step.visit.darts.map { it.position })
        assertTrue(step.visit.darts.all { it.targetSegment == 20 })
        // Kein Ring vorgegeben: Bei A2 zählt das ganze Segment.
        assertTrue(step.visit.darts.all { it.targetMultiplier == null })
    }

    @Test
    fun `all 99 default darts fit evenly into 33 visits`() {
        var state = start()
        repeat(33) { state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state }
        assertEquals(99, state.dartsThrown)
        assertTrue(game.isFinished(state))
        assertEquals(0, game.dartsInNextVisit(state))
    }

    @Test
    fun `a custom darts count that does not divide by three ends with a shorter visit`() {
        var state = start(GameSettings(plannedDarts = 100))
        repeat(33) { state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state }
        assertEquals(99, state.dartsThrown)
        assertEquals(1, game.dartsInNextVisit(state))
        assertFalse(game.isFinished(state))

        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit))).state
        assertEquals(100, state.dartsThrown)
        assertTrue(game.isFinished(state))
        assertEquals(0, game.dartsInNextVisit(state))
    }

    @Test
    fun `a visit with the wrong number of darts is rejected`() {
        val state = start()
        val tooFew = runCatching { game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit))) }
        assertTrue(tooFew.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `categories that do not belong to this exercise are rejected`() {
        val state = start()
        val result = runCatching {
            game.apply(state, VisitInput.Categories(List(3) { HitCategory.InnerMiss }))
        }
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `a total score input does not fit this exercise`() {
        val result = runCatching { game.apply(start(), VisitInput.Total(60, 3)) }
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `the result is the number of hits`() {
        var state = start(GameSettings(plannedDarts = 6))
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.Hit })).state
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.RightNeighbour })).state
        assertTrue(game.isFinished(state))
        assertEquals(3, game.resultValue(state))
        assertEquals(TargetPracticeGame.UNIT_HITS, game.resultUnit)
    }
}
