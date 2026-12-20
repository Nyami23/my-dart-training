package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * A10 Scoring Switch: nur der reale Wert im jeweils vorgegebenen Segment zählt
 * (docs/TRAINING_GAMES.md, A10).
 */
class ScoringSwitchGameTest {

    private val game = ScoringSwitchGame()

    private fun start(plannedDarts: Int = 100) =
        game.start(GameSettings(plannedDarts = plannedDarts, extras = "seed=42"), Random(0))

    @Test
    fun `the seed from settings is used instead of a random one`() {
        assertEquals(42L, start().seed)
    }

    @Test
    fun `the target sequence for a visit is reproducible from seed and visit index`() {
        val first = ScoringSwitchGame.visitTargets(42L, 0)
        val second = ScoringSwitchGame.visitTargets(42L, 0)
        assertEquals(first, second)
        assertEquals(3, first.size)
        assertTrue(first.all { it in ScoringSwitchGame.TARGET_SEGMENTS })
    }

    @Test
    fun `a dart on the given target scores its real value`() {
        val state = start()
        val target = ScoringSwitchGame.visitTargets(state.seed, 0).first()
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.triple(target), null, null)))
        assertEquals(target * 3, step.visit.value)
        assertEquals(target * 3, step.state.points)
    }

    @Test
    fun `a dart off target scores nothing`() {
        val state = start()
        val target = ScoringSwitchGame.visitTargets(state.seed, 0).first()
        val other = ScoringSwitchGame.TARGET_SEGMENTS.first { it != target }
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.single(other), null, null)))
        assertEquals(0, step.visit.value)
    }

    @Test
    fun `each dart is recorded with its target and the real hit, for resume and statistics`() {
        val state = start()
        val target = ScoringSwitchGame.visitTargets(state.seed, 0).first()
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.triple(target), null, null)))
        val dart = step.visit.darts.single()
        assertEquals(HitCategory.Hit, dart.category)
        assertEquals(target, dart.targetSegment)
        assertEquals(target, dart.hitSegment)
        assertEquals(3, dart.hitMultiplier)
    }

    @Test
    fun `the exercise ends after the planned number of darts`() {
        var state = start(plannedDarts = 3)
        state = game.apply(state, VisitInput.Fields(listOf(DartField.MISS, DartField.MISS, DartField.MISS))).state
        assertTrue(game.isFinished(state))
        assertEquals(0, game.dartsInNextVisit(state))
    }
}
