package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** A12 Konstanz: Ziel wandert nach Erfolgsserien, längste Serie zählt (docs/TRAINING_GAMES.md, A12). */
class ConsistencyGameTest {

    private val game = ConsistencyGame()

    private fun start(target: Int = 60, plannedVisits: Int = 30) =
        game.start(GameSettings(target = target, plannedVisits = plannedVisits), Random(0))

    @Test
    fun `a success below the step threshold keeps the target but grows the streak`() {
        var state = start()
        state = game.apply(state, VisitInput.Total(60, 3)).state
        assertEquals(60, state.target)
        assertEquals(1, state.streak)
    }

    @Test
    fun `five successes in a row raise the target`() {
        var state = start()
        repeat(5) { state = game.apply(state, VisitInput.Total(60, 3)).state }
        assertEquals(65, state.target)
        assertEquals(5, state.streak)
        assertEquals(5, state.longestStreak)
    }

    @Test
    fun `a failure lowers the target and breaks the streak`() {
        var state = start()
        state = game.apply(state, VisitInput.Total(60, 3)).state
        state = game.apply(state, VisitInput.Total(40, 3)).state
        assertEquals(55, state.target)
        assertEquals(0, state.streak)
        assertEquals(1, state.longestStreak)
    }

    @Test
    fun `the target never drops below the floor`() {
        var state = start(target = ConsistencyGame.FLOOR)
        state = game.apply(state, VisitInput.Total(0, 3)).state
        assertEquals(ConsistencyGame.FLOOR, state.target)
    }

    @Test
    fun `the result is the longest streak, not the sum`() {
        var state = start(plannedVisits = 6)
        repeat(5) { state = game.apply(state, VisitInput.Total(60, 3)).state }
        state = game.apply(state, VisitInput.Total(0, 3)).state
        assertTrue(game.isFinished(state))
        assertEquals(5, game.resultValue(state))
        assertEquals(ConsistencyGame.UNIT_STREAK, game.resultUnit)
    }
}
