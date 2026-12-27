package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F8 Random Checkout: 20 zufällige Reste aus 61–170, je Durchgang neun Darts (docs/TRAINING_GAMES.md, F8). */
class RandomCheckoutGameTest {

    private val game = RandomCheckoutGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `draws twenty values from the documented range`() {
        val state = start()
        assertEquals(20, state.values.size)
        state.values.forEach { assertTrue(it in 61..170) }
        assertEquals(state.values.first(), state.rest)
    }

    @Test
    fun `a checkout ends the round early and only its own darts count`() {
        val state = RandomCheckoutState(values = listOf(170, 61), rest = 170)
        var next = game.apply(state, VisitInput.Total(60, 3)).state
        next = game.apply(next, VisitInput.Total(70, 3)).state
        assertTrue(game.totalFinishesWithCheckout(next, 40))
        next = game.apply(next, VisitInput.Total(40, 3)).state
        assertEquals(61, next.rest)
        assertEquals(1, next.checkouts)
        assertEquals(9, next.totalDarts)
    }

    @Test
    fun `a round without a finish counts the full nine-dart budget and still moves on`() {
        val state = RandomCheckoutState(values = listOf(170, 61), rest = 170)
        var next = game.apply(state, VisitInput.Bust(3)).state
        next = game.apply(next, VisitInput.Bust(3)).state
        next = game.apply(next, VisitInput.Bust(3)).state
        assertEquals(61, next.rest)
        assertEquals(1, next.roundIndex)
        assertEquals(0, next.checkouts)
        assertEquals(9, next.totalDarts)
    }

    @Test
    fun `twenty rounds finish the exercise and the result is the number of checkouts`() {
        var state = start()
        repeat(20) {
            state = game.apply(state, VisitInput.Bust(3)).state
            state = game.apply(state, VisitInput.Bust(3)).state
            state = game.apply(state, VisitInput.Bust(3)).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(0, game.resultValue(state))
        assertEquals(RandomCheckoutGame.UNIT_CHECKOUTS, game.resultUnit)
    }
}
