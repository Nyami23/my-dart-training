package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** D4 Power Scoring: Ziel zyklisch T20/T19/T18, 108 Darts insgesamt (docs/TRAINING_GAMES.md, D4). */
class PowerScoringGameTest {

    private val game = PowerScoringGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `defaults to 108 darts, cycling T20, T19, T18`() {
        var state = start()
        assertEquals(108, state.plannedDarts)
        assertEquals("T20", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("T19", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("T18", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("T20", game.targets(state).single())
    }

    @Test
    fun `each hit counts one point`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss))).state
        assertEquals(2, state.hits)
        assertEquals(2, game.resultValue(state))
    }

    @Test
    fun `finishes after 108 darts, 36 per target`() {
        var state = start()
        repeat(36) {
            state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.Hit })).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(108, state.dartsThrown)
        assertEquals(108, game.resultValue(state))
    }
}
