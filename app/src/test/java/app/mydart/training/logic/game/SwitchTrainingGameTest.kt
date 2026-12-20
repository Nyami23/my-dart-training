package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** B6 Switch Training: Ringwert statt Punktwert zählt (docs/TRAINING_GAMES.md, B6). */
class SwitchTrainingGameTest {

    private val game = SwitchTrainingGame()

    private fun start(plannedDarts: Int = 100) =
        game.start(GameSettings(plannedDarts = plannedDarts, extras = "seed=42"), Random(0))

    @Test
    fun `the seed from settings is used instead of a random one`() {
        assertEquals(42L, start().seed)
    }

    @Test
    fun `a triple on target scores three points, not the real sixty points`() {
        val state = start()
        val target = SwitchTrainingGame.visitTargets(state.seed, 0).first()
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.triple(target), null, null)))
        assertEquals(3, step.visit.value)
        assertEquals(3, step.state.points)
    }

    @Test
    fun `a dart off target scores nothing`() {
        val state = start()
        val target = SwitchTrainingGame.visitTargets(state.seed, 0).first()
        val other = SwitchTrainingGame.TARGET_SEGMENTS.first { it != target }
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.single(other), null, null)))
        assertEquals(0, step.visit.value)
    }

    @Test
    fun `the target pool covers all of 1 to 20`() {
        val targets = (0 until 50).flatMap { SwitchTrainingGame.visitTargets(1L, it) }
        assertTrue(targets.all { it in 1..20 })
    }

    @Test
    fun `the exercise ends after the planned number of darts`() {
        var state = start(plannedDarts = 3)
        state = game.apply(state, VisitInput.Fields(listOf(DartField.MISS, DartField.MISS, DartField.MISS))).state
        assertTrue(game.isFinished(state))
        assertEquals(0, game.dartsInNextVisit(state))
    }
}
