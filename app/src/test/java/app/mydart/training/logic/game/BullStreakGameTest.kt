package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** E4 Bull Streak: zehn Leben, ein Fehlwurf kostet ein Leben und bricht die Serie (docs/TRAINING_GAMES.md, E4). */
class BullStreakGameTest {

    private val game = BullStreakGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `longer streak is better`() {
        assertFalse(game.lowerIsBetter)
    }

    @Test
    fun `a miss resets the streak but keeps the longest`() {
        var state = start()
        state = game.apply(
            state,
            VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss)),
        ).state
        assertEquals(0, state.streak)
        assertEquals(2, state.longestStreak)
        assertEquals(9, state.lives)
    }

    @Test
    fun `the exercise ends immediately at zero lives, later darts of the visit are not counted`() {
        var state = start()
        repeat(9) {
            state = game.apply(state, VisitInput.Categories(listOf(HitCategory.OtherMiss, HitCategory.Hit, HitCategory.Hit))).state
        }
        assertEquals(1, state.lives)
        assertFalse(game.isFinished(state))
        state = game.apply(
            state,
            VisitInput.Categories(listOf(HitCategory.OtherMiss, HitCategory.Hit, HitCategory.Hit)),
        ).state
        assertTrue(game.isFinished(state))
        assertEquals(0, state.lives)
        // Nur der erste, lebenbeendende Dart dieser Aufnahme wurde noch gezählt.
        assertEquals(9 * 3 + 1, state.dartsThrown)
    }

    @Test
    fun `sixty darts without a miss finish the exercise with the full streak`() {
        var state = start()
        repeat(20) {
            state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.Hit })).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(60, game.resultValue(state))
        assertEquals(10, state.lives)
    }
}
