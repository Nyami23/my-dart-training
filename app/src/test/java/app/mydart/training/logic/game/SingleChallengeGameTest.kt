package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** B5 Single Challenge: 99 Darts auf eine gewählte Zahl (docs/TRAINING_GAMES.md, B5). */
class SingleChallengeGameTest {

    private val game = SingleChallengeGame()

    private fun start(target: Int = 20, plannedDarts: Int = 99) =
        game.start(GameSettings(target = target, plannedDarts = plannedDarts), Random(0))

    @Test
    fun `the chosen number is the only target`() {
        assertEquals("7", game.targets(start(target = 7)).single())
    }

    @Test
    fun `the exercise ends after the planned number of darts`() {
        var state = start(plannedDarts = 6)
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss))).state
        assertTrue(!game.isFinished(state))
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss))).state
        assertTrue(game.isFinished(state))
        assertEquals(3, game.resultValue(state))
        assertEquals(SingleChallengeGame.UNIT_HITS, game.resultUnit)
    }
}
