package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** D3 99 Darts at Triple: alle sieben Einordnungen, voreingestellt T20 (docs/TRAINING_GAMES.md, D3). */
class TriplePracticeGameTest {

    private val game = TriplePracticeGame()

    private fun start(settings: GameSettings = GameSettings()) = game.start(settings, Random(0))

    @Test
    fun `defaults to triple 20 and 99 darts`() {
        val state = start()
        assertEquals("20", game.targets(state).single())
        assertEquals(99, state.plannedDarts)
    }

    @Test
    fun `offers all seven categories, one more than C4 for the double ring`() {
        val state = start()
        assertEquals(
            setOf(
                HitCategory.Hit,
                HitCategory.InnerMiss,
                HitCategory.OuterMiss,
                HitCategory.DoubleMiss,
                HitCategory.LeftNeighbour,
                HitCategory.RightNeighbour,
                HitCategory.OtherMiss,
            ),
            game.categoryOptions(state).toSet(),
        )
    }

    @Test
    fun `hits count as one point each`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.DoubleMiss, HitCategory.OuterMiss))).state
        assertEquals(1, state.hits)
        assertEquals(3, state.dartsThrown)
    }

    @Test
    fun `all 99 default darts fit evenly into 33 visits`() {
        var state = start()
        repeat(33) { state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.Hit })).state }
        assertEquals(0, game.dartsInNextVisit(state))
        assertTrue(game.isFinished(state))
        assertEquals(99, game.resultValue(state))
    }

    @Test
    fun `a custom darts count that does not divide by three ends with a shorter visit`() {
        var state = start(GameSettings(plannedDarts = 100))
        repeat(33) { state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.Hit })).state }
        assertEquals(1, game.dartsInNextVisit(state))
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit))).state
        assertTrue(game.isFinished(state))
        assertEquals(100, game.resultValue(state))
    }
}
