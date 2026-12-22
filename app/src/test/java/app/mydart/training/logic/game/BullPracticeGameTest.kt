package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** E1 100 Darts at Bull: Miss/25/50 je Dart, Ergebnis sind echte Bullpunkte (docs/TRAINING_GAMES.md, E1). */
class BullPracticeGameTest {

    private val game = BullPracticeGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `higher points is better`() {
        assertFalse(game.lowerIsBetter)
    }

    @Test
    fun `bullseye counts 50 and outer bull counts 25`() {
        var state = start()
        state = game.apply(
            state,
            VisitInput.Categories(listOf(HitCategory.Bullseye, HitCategory.OuterBull, HitCategory.OtherMiss)),
        ).state
        assertEquals(75, game.resultValue(state))
    }

    @Test
    fun `the last visit can be shorter than three darts`() {
        var state = start()
        repeat(33) {
            state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        }
        assertEquals(1, game.dartsInNextVisit(state))
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Bullseye))).state
        assertTrue(game.isFinished(state))
        assertEquals(50, game.resultValue(state))
    }
}
