package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** E6 Bull Switch: sieben feste Zielkombinationen, zyklisch über 33 Aufnahmen (docs/TRAINING_GAMES.md, E6). */
class BullSwitchGameTest {

    private val game = BullSwitchGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `higher hit count is better`() {
        assertFalse(game.lowerIsBetter)
    }

    @Test
    fun `the first visit asks for 20, bull, 20`() {
        assertEquals(listOf("20", "Bull", "20"), game.targets(start()))
    }

    @Test
    fun `matching number, either bull ring and a miss`() {
        var state = start()
        state = game.apply(
            state,
            VisitInput.Fields(listOf(DartField.triple(20), DartField.OUTER_BULL, DartField.single(5))),
        ).state
        // T20 zählt als "20" (ganzes Segment), OUTER_BULL als "Bull", S5 ist kein "20".
        assertEquals(2, game.resultValue(state))
    }

    @Test
    fun `triple ring with any number counts for a triple-only slot`() {
        var state = start()
        // Zweite Aufnahme der Rotation: 19, Bull, 19.
        state = game.apply(state, VisitInput.Fields(List(3) { DartField.MISS })).state
        assertEquals(listOf("19", "Bull", "19"), game.targets(state))
    }

    @Test
    fun `the sixth combination needs any triple twice and then bull`() {
        var state = start()
        repeat(5) {
            state = game.apply(state, VisitInput.Fields(List(3) { DartField.MISS })).state
        }
        assertEquals(listOf("Triple", "Triple", "Bull"), game.targets(state))
        state = game.apply(
            state,
            VisitInput.Fields(listOf(DartField.triple(7), DartField.triple(14), DartField.BULL)),
        ).state
        assertEquals(3, game.resultValue(state))
    }

    @Test
    fun `33 visits finish the exercise`() {
        var state = start()
        repeat(33) {
            state = game.apply(state, VisitInput.Fields(List(3) { DartField.MISS })).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(0, game.dartsInNextVisit(state))
    }
}
