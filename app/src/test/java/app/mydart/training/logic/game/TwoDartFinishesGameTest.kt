package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F4 2-Dart-Finishes: 20 zufällige, mit zwei Darts lösbare Reste (docs/TRAINING_GAMES.md, F4). */
class TwoDartFinishesGameTest {

    private val game = TwoDartFinishesGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `draws twenty values from the range, all finishable with two darts`() {
        val state = start()
        assertEquals(20, state.values.size)
        state.values.forEach { value ->
            assertTrue(value in 41..110)
            assertTrue(ScoreRules.canFinish(value, 2, FinishRule.DoubleOut))
        }
    }

    @Test
    fun `a checkout within the budget counts and moves to the next value`() {
        val state = start()
        val step = game.apply(state, VisitInput.Total(state.rest, 2))
        assertEquals(1, step.visit.value)
        assertEquals(1, step.state.checkouts)
        assertEquals(1, step.state.index)
        assertEquals(2, step.state.dartsThrown)
    }

    @Test
    fun `a failed attempt still moves on and counts the full two-dart budget`() {
        val state = TwoDartFinishesState(values = listOf(50, 60))
        val step = game.apply(state, VisitInput.Total(20, 2))
        assertEquals(0, step.visit.value)
        assertEquals(1, step.state.index)
        assertEquals(60, step.state.rest)
        assertEquals(2, step.state.dartsThrown)
    }

    @Test
    fun `an explicit bust also moves to the next value`() {
        val state = TwoDartFinishesState(values = listOf(50, 60))
        val step = game.apply(state, VisitInput.Bust(2))
        assertEquals(0, step.visit.value)
        assertTrue(step.visit.bust)
        assertEquals(1, step.state.index)
        assertEquals(60, step.state.rest)
    }

    @Test
    fun `a total that would need three darts to check out is rejected`() {
        // 99 lässt sich zwar als Summe mit zwei Darts werfen (T19, T14), aber nicht auschecken:
        // keiner der beiden Darts ist ein Doppel (docs/TRAINING_GAMES.md, F3-Hinweis gilt analog).
        val state = TwoDartFinishesState(values = listOf(99))
        assertEquals(RejectReason.CannotFinish, game.validateTotal(state, 99))
    }

    @Test
    fun `the budget is two darts per value, matching the dialog's upper bound`() {
        assertEquals(2, game.dartsInNextVisit(start()))
    }

    @Test
    fun `twenty rounds finish the exercise and the result is the number of checkouts`() {
        var state = start()
        repeat(20) { state = game.apply(state, VisitInput.Bust(2)).state }
        assertTrue(game.isFinished(state))
        assertEquals(0, game.resultValue(state))
        assertEquals(TwoDartFinishesGame.UNIT_CHECKOUTS, game.resultUnit)
    }
}
