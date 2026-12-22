package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** E5 Bull Scoring: Ergebnis 25 je äußerem Bull plus 50 je Bullseye (docs/TRAINING_GAMES.md, E5). */
class BullScoringGameTest {

    private val game = BullScoringGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `higher points is better`() {
        assertFalse(game.lowerIsBetter)
    }

    @Test
    fun `the formula is 25 per outer bull plus 50 per bullseye`() {
        var state = start()
        state = game.apply(
            state,
            VisitInput.Categories(listOf(HitCategory.OuterBull, HitCategory.OuterBull, HitCategory.Bullseye)),
        ).state
        assertEquals(100, game.resultValue(state))
    }

    @Test
    fun `sixty darts finish the exercise`() {
        var state = start()
        repeat(20) {
            state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(0, game.dartsInNextVisit(state))
    }
}
