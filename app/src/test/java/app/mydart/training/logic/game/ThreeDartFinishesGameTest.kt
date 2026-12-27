package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.ScoreRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F5 3-Dart-Finishes: 20 zufällige, mit drei Darts lösbare Reste (docs/TRAINING_GAMES.md, F5). */
class ThreeDartFinishesGameTest {

    private val game = ThreeDartFinishesGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `draws twenty values from the range, excluding the bogey numbers`() {
        val state = start()
        assertEquals(20, state.values.size)
        state.values.forEach { value ->
            assertTrue(value in 41..170)
            assertTrue(ScoreRules.canFinish(value, 3, FinishRule.DoubleOut))
        }
        assertTrue(state.values.none { it in setOf(159, 162, 163, 165, 166, 168, 169) })
    }

    @Test
    fun `a checkout with fewer than three darts still counts and moves on`() {
        val state = ThreeDartFinishesState(values = listOf(100, 50))
        val step = game.apply(state, VisitInput.Total(100, 2))
        assertEquals(1, step.visit.value)
        assertEquals(1, step.state.checkouts)
        assertEquals(50, step.state.rest)
        assertEquals(2, step.state.dartsThrown)
    }

    @Test
    fun `a failed attempt counts the full three-dart budget and moves on`() {
        val state = ThreeDartFinishesState(values = listOf(100, 50))
        val step = game.apply(state, VisitInput.Total(20, 3)).state
        assertEquals(50, step.rest)
        assertEquals(3, step.dartsThrown)
        assertEquals(0, step.checkouts)
    }

    @Test
    fun `twenty rounds finish the exercise and the result is the number of checkouts`() {
        var state = start()
        repeat(20) { state = game.apply(state, VisitInput.Bust(3)).state }
        assertTrue(game.isFinished(state))
        assertEquals(0, game.resultValue(state))
        assertEquals(ThreeDartFinishesGame.UNIT_CHECKOUTS, game.resultUnit)
    }
}
