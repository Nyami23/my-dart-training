package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** B9 Number Master: zehn Treffer netto je Ziel (docs/TRAINING_GAMES.md, B9). */
class NumberMasterGameTest {

    private val game = NumberMasterGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `the net counter carries over across visits until it reaches ten`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit))).state
        assertEquals(3, state.net)
        assertEquals("1", game.targets(state).single())
    }

    @Test
    fun `a net of at least ten advances to the next target and resets the counter`() {
        var state = start()
        // Je Aufnahme +3 netto: nach der vierten Aufnahme steht der Zähler bei 12, also über zehn.
        repeat(4) {
            state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit))).state
        }
        assertEquals("2", game.targets(state).single())
        assertEquals(0, state.net)
    }

    @Test
    fun `a negative net counter is allowed`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals(-3, state.net)
    }

    @Test
    fun `fewer darts is better and the sequence ends at bull`() {
        assertTrue(game.lowerIsBetter)
        var state = start()
        repeat(21) {
            repeat(4) {
                state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit))).state
            }
        }
        assertTrue(game.isFinished(state))
        assertEquals(NumberMasterGame.UNIT_DARTS, game.resultUnit)
    }
}
