package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** B3 Big Singles: 1 bis 20, nur das große Single zählt (docs/TRAINING_GAMES.md, B3). */
class BigSinglesGameTest {

    private val game = BigSinglesGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `the number advances after every visit regardless of the result`() {
        var state = start()
        assertEquals("1", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("2", game.targets(state).single())
    }

    @Test
    fun `the result is the total number of hits`() {
        var state = start()
        repeat(20) {
            state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss))).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(40, game.resultValue(state))
        assertEquals(BigSinglesGame.UNIT_HITS, game.resultUnit)
    }
}
