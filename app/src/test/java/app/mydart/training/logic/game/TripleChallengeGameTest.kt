package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** D8 Triple Challenge: jedes Triple von T10 bis T20 zählt einen Punkt, kein festes Ziel (docs/TRAINING_GAMES.md, D8). */
class TripleChallengeGameTest {

    private val game = TripleChallengeGame()

    private fun start(plannedDarts: Int = 99) = game.start(GameSettings(plannedDarts = plannedDarts), Random(0))

    @Test
    fun `no fixed target is shown`() {
        assertTrue(game.targets(start()).isEmpty())
    }

    @Test
    fun `a triple from T10 to T20 scores a point`() {
        val state = start()
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.triple(15), null, null)))
        assertEquals(1, step.visit.value)
        assertEquals(1, step.state.hits)
    }

    @Test
    fun `a triple outside T10 to T20 scores nothing`() {
        val state = start()
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.triple(5), null, null)))
        assertEquals(0, step.visit.value)
    }

    @Test
    fun `a single on a valid number scores nothing, only the triple ring counts`() {
        val state = start()
        val step = game.apply(state, VisitInput.Fields(listOf(DartField.single(20), null, null)))
        assertEquals(0, step.visit.value)
    }

    @Test
    fun `finishes after 99 darts`() {
        var state = start()
        repeat(33) {
            state = game.apply(state, VisitInput.Fields(listOf(DartField.triple(20), DartField.triple(19), DartField.triple(18)))).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(99, state.dartsThrown)
        assertEquals(99, game.resultValue(state))
    }
}
