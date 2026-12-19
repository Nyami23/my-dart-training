package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Ablauf, Rücknahme und Fortsetzen einer Übung (docs/ACCEPTANCE_TESTS.md, T14 und T16). */
class GameRunnerTest {

    private val game = TargetPracticeGame("A2", 20)
    private val settings = GameSettings(target = 20, plannedDarts = 9)

    private fun runner() = GameRunner.start(game, settings, Random(1))

    private fun hits(count: Int) = VisitInput.Categories(
        List(3) { if (it < count) HitCategory.Hit else HitCategory.OtherMiss },
    )

    @Test
    fun `a fresh run has nothing to undo`() {
        val runner = runner()
        assertFalse(runner.canUndo)
        assertEquals(0, runner.visitCount)
        assertEquals(listOf("20"), runner.targets)
    }

    @Test
    fun `undo restores the state before the last visit`() {
        val runner = runner()
        runner.apply(hits(3))
        runner.apply(hits(1))
        assertEquals(4, runner.progress.value)
        assertEquals(2, runner.visitCount)

        assertTrue(runner.undo())
        assertEquals(3, runner.progress.value)
        assertEquals(1, runner.visitCount)
    }

    @Test
    fun `undo stops at the start`() {
        val runner = runner()
        runner.apply(hits(2))
        assertTrue(runner.undo())
        assertFalse(runner.undo())
        assertEquals(0, runner.progress.dartsThrown)
    }

    @Test
    fun `a finished run reports its result`() {
        val runner = runner()
        repeat(3) { runner.apply(hits(2)) }
        assertTrue(runner.isFinished)
        assertEquals(6, runner.resultValue)
    }

    @Test
    fun `resuming replays the recorded visits`() {
        val inputs = listOf(hits(3), hits(0))
        val resumed = GameRunner.resume(game, settings, Random(1), inputs)

        assertEquals(3, resumed.progress.value)
        assertEquals(6, resumed.progress.dartsThrown)
        assertEquals(2, resumed.visitCount)
        // Nach dem Fortsetzen lässt sich weiterspielen und zurücknehmen wie zuvor.
        assertTrue(resumed.canUndo)
        resumed.apply(hits(1))
        assertTrue(resumed.isFinished)
        assertEquals(4, resumed.resultValue)
    }
}
