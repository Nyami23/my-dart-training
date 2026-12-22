package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** C5 Lieblingsdoppel: eigene Liste in fester Reihenfolge (docs/TRAINING_GAMES.md, C5). */
class FavouriteDoublesGameTest {

    private val game = FavouriteDoublesGame()

    @Test
    fun `uses the default list when nothing is configured`() {
        val state = game.start(GameSettings(), Random(0))
        assertEquals(FavouriteDoublesGame.DEFAULT_DOUBLES.first().toString(), game.targets(state).single())
    }

    @Test
    fun `a custom list overrides the default order`() {
        val settings = GameSettings().withExtra(FavouriteDoublesGame.DOUBLES_KEY, "12,18,6")
        val state = game.start(settings, Random(0))
        assertEquals("12", game.targets(state).single())
    }

    @Test
    fun `hits accumulate across the whole list`() {
        val settings = GameSettings().withExtra(FavouriteDoublesGame.DOUBLES_KEY, "12,18")
        var state = game.start(settings, Random(0))
        state = game.apply(state, VisitInput.Hits(2, 3)).state
        assertEquals("18", game.targets(state).single())
        state = game.apply(state, VisitInput.Hits(1, 3)).state
        assertTrue(game.isFinished(state))
        assertEquals(3, game.resultValue(state))
        assertEquals(6, state.dartsThrown)
    }
}
