package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** B7 Grouping: Anzahl erfüllter Gruppen zählt (docs/TRAINING_GAMES.md, B7). */
class GroupingGameTest {

    private val game = GroupingGame()

    private fun start(variant: GroupingVariant? = null, plannedVisits: Int = 3): GroupingState {
        val settings = GameSettings(plannedVisits = plannedVisits).let {
            if (variant != null) it.withExtra(GroupingGame.VARIANT_KEY, variant.name) else it
        }
        return game.start(settings, Random(0))
    }

    @Test
    fun `same number succeeds regardless of the ring`() {
        val state = start(GroupingVariant.SameNumber)
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.single(20), DartField.double(20), DartField.triple(20))))
        assertEquals(1, step.visit.value)
        assertEquals(1, step.state.successCount)
    }

    @Test
    fun `same field requires the exact same field`() {
        val state = start(GroupingVariant.SameField)
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.single(20), DartField.double(20), DartField.single(20))))
        assertEquals(0, step.visit.value)
    }

    @Test
    fun `a first dart miss never succeeds`() {
        val state = start(GroupingVariant.SameNumber)
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.MISS, DartField.single(20), DartField.single(20))))
        assertEquals(0, step.visit.value)
    }

    @Test
    fun `the result is the number of successful groups`() {
        var state = start(GroupingVariant.SameNumber, plannedVisits = 2)
        state = game.apply(state, VisitInput.Fields(listOf(DartField.single(20), DartField.single(20), DartField.single(20)))).state
        state = game.apply(state, VisitInput.Fields(listOf(DartField.single(1), DartField.single(2), DartField.single(3)))).state
        assertTrue(game.isFinished(state))
        assertEquals(1, game.resultValue(state))
        assertEquals(GroupingGame.UNIT_GROUPS, game.resultUnit)
    }

    @Test
    fun `the default variant is same number`() {
        assertEquals(GroupingVariant.SameNumber, start().variant)
    }
}
