package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F14 Lieblingsfinishes: eigene Liste von Resten, fest oder zufällig (docs/TRAINING_GAMES.md, F14). */
class FavouriteFinishesGameTest {

    private val game = FavouriteFinishesGame()

    @Test
    fun `without a custom list, the default finishes are used in a fixed, repeating order`() {
        val state = game.start(GameSettings(), Random(0))
        assertEquals(20, state.values.size)
        val expected = List(20) { FavouriteFinishesGame.DEFAULT_FINISHES[it % FavouriteFinishesGame.DEFAULT_FINISHES.size] }
        assertEquals(expected, state.values)
    }

    @Test
    fun `a custom list from the settings is used instead of the default`() {
        val settings = GameSettings().withExtra(FavouriteFinishesGame.FINISHES_KEY, "40,32")
        val state = game.start(settings, Random(0))
        assertEquals(List(20) { listOf(40, 32)[it % 2] }, state.values)
    }

    @Test
    fun `invalid custom values are discarded, falling back to the default when nothing remains`() {
        val settings = GameSettings().withExtra(FavouriteFinishesGame.FINISHES_KEY, "0,1,999")
        val state = game.start(settings, Random(0))
        assertEquals(FavouriteFinishesGame.DEFAULT_FINISHES.first(), state.values.first())
    }

    @Test
    fun `random order draws only from the configured list`() {
        val settings = GameSettings()
            .withExtra(FavouriteFinishesGame.FINISHES_KEY, "40,32")
            .withExtra(FavouriteFinishesGame.ORDER_KEY, FavouriteFinishesGame.ORDER_RANDOM)
        val state = game.start(settings, Random(0))
        assertTrue(state.values.all { it == 40 || it == 32 })
    }

    @Test
    fun `a checkout ends the round early and moves to the next value`() {
        val state = FavouriteFinishesState(values = listOf(40, 32), rest = 40)
        val step = game.apply(state, VisitInput.Total(40, 2))
        assertEquals(1, step.visit.value)
        assertEquals(32, step.state.rest)
        assertEquals(1, step.state.checkouts)
    }

    @Test
    fun `twenty rounds finish the exercise and the result is the number of checkouts`() {
        var state = game.start(GameSettings(), Random(0))
        repeat(20) {
            state = game.apply(state, VisitInput.Bust(3)).state
            state = game.apply(state, VisitInput.Bust(3)).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(0, game.resultValue(state))
        assertEquals(FavouriteFinishesGame.UNIT_CHECKOUTS, game.resultUnit)
    }
}
