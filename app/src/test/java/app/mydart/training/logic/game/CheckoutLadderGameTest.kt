package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** F9 Checkout Ladder: Rest wandert +5 nach Erfolg, −1 nach Fehlschlag (docs/TRAINING_GAMES.md, F9). */
class CheckoutLadderGameTest {

    private val game = CheckoutLadderGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `starts at rest 61`() {
        assertEquals(61, start().rest)
    }

    @Test
    fun `a checkout raises the next rest by five`() {
        val step = game.apply(start(), VisitInput.Total(61, 2))
        assertEquals(66, step.state.rest)
        assertEquals(1, step.state.checkouts)
        assertEquals(1, step.state.roundsPlayed)
    }

    @Test
    fun `a failed round after the full budget lowers the next rest by one`() {
        var state = start()
        state = game.apply(state, VisitInput.Bust(3)).state
        state = game.apply(state, VisitInput.Bust(3)).state
        assertEquals(60, state.rest)
        assertEquals(1, state.roundsPlayed)
    }

    @Test
    fun `the rest never drops below two or rises above 170`() {
        var state = CheckoutLadderState(rest = 2)
        state = game.apply(state, VisitInput.Bust(3)).state
        state = game.apply(state, VisitInput.Bust(3)).state
        assertEquals(2, state.rest)

        var high = CheckoutLadderState(rest = 170)
        high = game.apply(high, VisitInput.Total(170, 3)).state
        assertEquals(170, high.rest)
    }

    @Test
    fun `twenty rounds finish the exercise and the result is the number of checkouts`() {
        var state = start()
        repeat(20) {
            state = game.apply(state, VisitInput.Bust(3)).state
            state = game.apply(state, VisitInput.Bust(3)).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(0, game.resultValue(state))
        assertEquals(CheckoutLadderGame.UNIT_CHECKOUTS, game.resultUnit)
    }
}
