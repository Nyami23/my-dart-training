package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** B1 Around the Clock: 1 bis 20 dann Bull, weniger Darts ist besser (docs/TRAINING_GAMES.md, B1). */
class AroundTheClockGameTest {

    private val game = AroundTheClockGame()

    private fun start() = game.start(GameSettings(), Random(0))

    @Test
    fun `fewer darts is better`() {
        assertTrue(game.lowerIsBetter)
    }

    @Test
    fun `a hit advances to the next target`() {
        var state = start()
        assertEquals("1", game.targets(state).single())
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.OtherMiss, HitCategory.Hit, HitCategory.OtherMiss))).state
        assertEquals("2", game.targets(state).single())
        assertEquals(3, state.dartsThrown)
    }

    @Test
    fun `no hit repeats the same target`() {
        var state = start()
        state = game.apply(state, VisitInput.Categories(List(3) { HitCategory.OtherMiss })).state
        assertEquals("1", game.targets(state).single())
        assertEquals(3, state.dartsThrown)
    }

    @Test
    fun `the sequence ends at bull and the result is the total darts thrown`() {
        var state = start()
        repeat(21) {
            state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss))).state
        }
        assertTrue(game.isFinished(state))
        assertEquals(63, game.resultValue(state))
        assertEquals(AroundTheClockGame.UNIT_DARTS, game.resultUnit)
    }

    // --- Modus "Fortlaufend" ----------------------------------------------------------------

    private fun startContinuous() =
        game.start(GameSettings(extras = "advance=hit"), Random(0))

    @Test
    fun `per visit is the default mode`() {
        assertEquals(AroundTheClockAdvance.PerVisit, start().advanceMode)
    }

    @Test
    fun `continuous mode advances the target within the same visit`() {
        var state = startContinuous()
        state = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit))).state
        assertEquals("4", game.targets(state).single())
        assertEquals(3, state.dartsThrown)
    }

    @Test
    fun `continuous mode live target updates after each dart of the open draft`() {
        val state = startContinuous()
        assertEquals("1", game.liveTargets(state, listOf(null, null, null)).single())
        assertEquals("2", game.liveTargets(state, listOf(HitCategory.Hit, null, null)).single())
        assertEquals("1", game.liveTargets(state, listOf(HitCategory.OtherMiss, null, null)).single())
        assertEquals("3", game.liveTargets(state, listOf(HitCategory.Hit, HitCategory.Hit, null)).single())
    }

    @Test
    fun `classic mode live target never changes within the open draft`() {
        val state = start()
        assertEquals("1", game.liveTargets(state, listOf(HitCategory.Hit, null, null)).single())
    }

    @Test
    fun `continuous mode finishing mid-visit leaves the trailing darts without further effect`() {
        // Nur noch Bull fehlt: 20 Treffer bereits verbucht (index 20 von 21, 0-basiert).
        val state = AroundTheClockState(index = 20, dartsThrown = 60, advanceMode = AroundTheClockAdvance.PerHit)
        assertEquals("Bull", game.targets(state).single())

        // Treffer im ersten Dart beendet die Uebung, die zwei weiteren Darts dieser Aufnahme
        // bleiben ohne weitere Wirkung.
        val step = game.apply(state, VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss)))
        assertTrue(game.isFinished(step.state))
        assertEquals(63, game.resultValue(step.state))
        assertEquals(listOf("Bull", "Bull", "Bull"), step.visit.darts.map { label(it.targetSegment!!) })
    }

    private fun label(segment: Int) = if (segment == app.mydart.training.logic.DartField.BULL_SEGMENT) "Bull" else segment.toString()
}
