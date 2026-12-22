package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** C4 100 Darts at Double: alle sechs Einordnungen, voreingestellt D20 (docs/TRAINING_GAMES.md, C4). */
class DoublePracticeGameTest {

    private val game = DoublePracticeGame()

    private fun start(settings: GameSettings = GameSettings()) = game.start(settings, Random(0))

    @Test
    fun `defaults to double 20 and 100 darts`() {
        val state = start()
        assertEquals("20", game.targets(state).single())
        assertEquals(100, state.plannedDarts)
    }

    @Test
    fun `offers all six categories`() {
        val state = start()
        assertEquals(
            setOf(
                HitCategory.Hit,
                HitCategory.InnerMiss,
                HitCategory.OuterMiss,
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
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.InnerMiss, HitCategory.OuterMiss))).state
        assertEquals(1, state.hits)
        assertEquals(3, state.dartsThrown)
    }

    @Test
    fun `the last visit is shorter because 100 does not divide by three`() {
        var state = start()
        repeat(33) { state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.Hit })).state }
        assertEquals(1, game.dartsInNextVisit(state))
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit))).state
        assertTrue(game.isFinished(state))
        assertEquals(100, game.resultValue(state))
    }
}
