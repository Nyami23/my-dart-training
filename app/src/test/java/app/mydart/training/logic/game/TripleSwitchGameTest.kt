package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * D5 Triple Switch: nur ein echter Tripletreffer auf dem vorgegebenen Ziel zählt, anders als bei
 * A10, dessen Zielfolge hier wiederverwendet wird (docs/TRAINING_GAMES.md, D5).
 */
class TripleSwitchGameTest {

    private val game = TripleSwitchGame()

    private fun start(plannedDarts: Int = 100) =
        game.start(GameSettings(plannedDarts = plannedDarts, extras = "seed=42"), Random(0))

    @Test
    fun `the seed from settings is used instead of a random one`() {
        assertEquals(42L, start().seed)
    }

    @Test
    fun `reuses A10's target sequence for the same seed`() {
        val state = start()
        assertEquals(ScoringSwitchGame.visitTargets(42L, 0).map { "T$it" }, game.targets(state))
    }

    @Test
    fun `a true triple hit on the given target scores one point`() {
        val state = start()
        val target = ScoringSwitchGame.visitTargets(state.seed, 0).first()
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.triple(target), null, null)))
        assertEquals(1, step.visit.value)
        assertEquals(1, step.state.points)
    }

    @Test
    fun `hitting the target segment as a single still scores nothing`() {
        val state = start()
        val target = ScoringSwitchGame.visitTargets(state.seed, 0).first()
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.single(target), null, null)))
        assertEquals(0, step.visit.value)
    }

    @Test
    fun `a triple off target scores nothing`() {
        val state = start()
        val target = ScoringSwitchGame.visitTargets(state.seed, 0).first()
        val other = ScoringSwitchGame.TARGET_SEGMENTS.first { it != target }
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.triple(other), null, null)))
        assertEquals(0, step.visit.value)
    }

    @Test
    fun `the exercise ends after the planned number of darts`() {
        var state = start(plannedDarts = 3)
        state = game.apply(state, VisitInput.Fields(listOf(DartField.MISS, DartField.MISS, DartField.MISS))).state
        assertTrue(game.isFinished(state))
        assertEquals(0, game.dartsInNextVisit(state))
    }
}
