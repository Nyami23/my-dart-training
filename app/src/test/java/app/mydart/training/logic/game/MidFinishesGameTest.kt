package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F11 Mid Finishes: 20 zufällige Reste aus 41–80, je Durchgang sechs Darts (docs/TRAINING_GAMES.md, F11). */
class MidFinishesGameTest {

    private val game = MidFinishesGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `draws twenty values from the documented range`() {
        val state = start()
        assertEquals(20, state.values.size)
        state.values.forEach { assertTrue(it in 41..80) }
        assertEquals(state.values.first(), state.rest)
    }

    @Test
    fun `a checkout ends the round early and moves to the next value`() {
        val state = MidFinishesState(values = listOf(60, 50), rest = 60)
        val step = game.apply(state, VisitInput.Total(60, 2))
        assertEquals(1, step.visit.value)
        assertEquals(50, step.state.rest)
        assertEquals(1, step.state.checkouts)
    }

    @Test
    fun `a round without a finish counts the full six-dart budget and still moves on`() {
        val state = MidFinishesState(values = listOf(60, 50), rest = 60)
        var next = game.apply(state, VisitInput.Bust(3)).state
        next = game.apply(next, VisitInput.Bust(3)).state
        assertEquals(50, next.rest)
        assertEquals(6, next.totalDarts)
        assertEquals(0, next.checkouts)
    }

    @Test
    fun `twenty rounds finish the exercise and the result is the number of checkouts`() {
        var state = start()
        repeat(20) {
            state = game.apply(state, VisitInput.Bust(3)).state
            state = game.apply(state, VisitInput.Bust(3)).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(0, game.resultValue(state))
        assertEquals(MidFinishesGame.UNIT_CHECKOUTS, game.resultUnit)
    }
}
