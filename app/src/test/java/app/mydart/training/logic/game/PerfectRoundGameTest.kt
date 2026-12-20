package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** B10 Perfect Round: perfekte Aufnahmen zählen, das Zeitlimit liegt außerhalb der Spiellogik. */
class PerfectRoundGameTest {

    private val game = PerfectRoundGame()

    private fun start(seed: Long = 1L) =
        game.start(GameSettings(extras = "seed=$seed"), Random(0))

    @Test
    fun `never finishes by itself, the time limit lives in the view model`() {
        assertFalse(game.isFinished(start()))
    }

    @Test
    fun `a perfect visit draws a new combination and counts a perfect round`() {
        val state = start()
        val before = game.targets(state)
        val step = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit)))
        assertEquals(1, step.state.perfectCount)
        assertNotEquals(before, game.targets(step.state))
    }

    @Test
    fun `a failed visit repeats the same combination`() {
        val state = start()
        val before = game.targets(state)
        val step = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.Hit)))
        assertEquals(0, step.state.perfectCount)
        assertEquals(before, game.targets(step.state))
    }

    @Test
    fun `the result is the count of perfect rounds, not darts thrown`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.Hit })).state
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals(1, game.resultValue(state))
        assertEquals(6, state.dartsThrown)
        assertEquals(PerfectRoundGame.UNIT_ROUNDS, game.resultUnit)
    }

    @Test
    fun `three distinct targets between 1 and 20 are drawn`() {
        val targets = PerfectRoundGame.roundTargets(1L, 0)
        assertEquals(3, targets.toSet().size)
        assertTrue(targets.all { it in 1..20 })
    }
}
