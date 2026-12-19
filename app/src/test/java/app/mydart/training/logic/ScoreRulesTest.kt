package app.mydart.training.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Erreichbare Summen und Checkouts. Die Fälle stammen aus docs/ACCEPTANCE_TESTS.md (T01 bis T03). */
class ScoreRulesTest {

    @Test
    fun `T01 two dart checkouts from 41 to 110 exclude exactly the known impossible rests`() {
        val impossible = (41..110).filterNot { ScoreRules.canFinish(it, 2, FinishRule.DoubleOut) }
        assertEquals(listOf(99, 102, 103, 105, 106, 108, 109), impossible)
        // 110 geht nur über T20 und Bullseye.
        assertTrue(ScoreRules.canFinish(110, 2, FinishRule.DoubleOut))
    }

    @Test
    fun `T02 three dart checkouts from 2 to 170 exclude exactly the known impossible rests`() {
        val impossible = (2..170).filterNot { ScoreRules.canFinish(it, 3, FinishRule.DoubleOut) }
        assertEquals(listOf(159, 162, 163, 165, 166, 168, 169), impossible)
    }

    @Test
    fun `T03 totals of 163 and 179 cannot be thrown with three darts`() {
        assertFalse(ScoreRules.isPossibleTotal(163, 3))
        assertFalse(ScoreRules.isPossibleTotal(179, 3))
        assertTrue(ScoreRules.isPossibleTotal(180, 3))
        assertTrue(ScoreRules.isPossibleTotal(171, 3))
    }

    @Test
    fun `T03 a single dart cannot score 110`() {
        assertFalse(ScoreRules.isPossibleTotal(110, 1))
        assertTrue(ScoreRules.isPossibleTotal(60, 1))
        // Mit Fehlwurf kann jede Summe der kürzeren Aufnahme auch mit mehr Darts erreicht werden.
        assertTrue(ScoreRules.isPossibleTotal(60, 3))
    }

    @Test
    fun `a total beyond 180 is never possible`() {
        assertFalse(ScoreRules.isPossibleTotal(181, 3))
        assertFalse(ScoreRules.isPossibleTotal(-1, 3))
    }

    @Test
    fun `double out cannot finish 1 or 0 and finishes 2 with D1`() {
        assertFalse(ScoreRules.canFinish(1, 3, FinishRule.DoubleOut))
        assertFalse(ScoreRules.canFinish(0, 3, FinishRule.DoubleOut))
        assertTrue(ScoreRules.canFinish(2, 1, FinishRule.DoubleOut))
        assertTrue(ScoreRules.canFinish(170, 3, FinishRule.DoubleOut))
    }

    @Test
    fun `single out finishes with any dart so 1 and 159 are possible`() {
        assertTrue(ScoreRules.canFinish(1, 1, FinishRule.SingleOut))
        assertTrue(ScoreRules.canFinish(159, 3, FinishRule.SingleOut))
        assertFalse(ScoreRules.canFinish(163, 3, FinishRule.SingleOut))
    }
}
