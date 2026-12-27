package app.mydart.training.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Auswertung einer X01-Aufnahme: Rest, Bust, Checkout und Gesamtscore-Prüfung (T04, T14). */
class X01RulesTest {

    private val s20 = DartField.single(20)
    private val d20 = DartField.double(20)
    private val t20 = DartField.triple(20)

    @Test
    fun `a normal visit lowers the remaining score`() {
        val visit = X01Rules.evaluateDarts(501, listOf(t20, DartField.single(5), DartField.single(19)), FinishRule.DoubleOut)
        assertEquals(VisitOutcome.Normal, visit.outcome)
        assertEquals(84, visit.score)
        assertEquals(417, visit.restAfter)
    }

    @Test
    fun `T04 D20 checks out 40 with double out`() {
        val visit = X01Rules.evaluateDarts(40, listOf(d20), FinishRule.DoubleOut)
        assertEquals(VisitOutcome.Checkout, visit.outcome)
        assertEquals(0, visit.restAfter)
    }

    @Test
    fun `T04 two singles reaching zero are a bust with double out`() {
        val visit = X01Rules.evaluateDarts(40, listOf(s20, s20), FinishRule.DoubleOut)
        assertEquals(VisitOutcome.Bust, visit.outcome)
        assertEquals(40, visit.restAfter)
        assertEquals(0, visit.score)
    }

    @Test
    fun `T04 leaving 1 is a bust with double out`() {
        val visit = X01Rules.evaluateDarts(40, listOf(s20, DartField.single(19)), FinishRule.DoubleOut)
        assertEquals(VisitOutcome.Bust, visit.outcome)
        assertEquals(40, visit.restAfter)
    }

    @Test
    fun `T04 a triple that overshoots is a bust`() {
        val visit = X01Rules.evaluateDarts(40, listOf(t20), FinishRule.DoubleOut)
        assertEquals(VisitOutcome.Bust, visit.outcome)
        assertEquals(40, visit.restAfter)
    }

    @Test
    fun `T04 single out allows two singles to finish`() {
        val visit = X01Rules.evaluateDarts(40, listOf(s20, s20), FinishRule.SingleOut)
        assertEquals(VisitOutcome.Checkout, visit.outcome)
    }

    @Test
    fun `single out has no bust at rest 1`() {
        val visit = X01Rules.evaluateDarts(2, listOf(DartField.single(1)), FinishRule.SingleOut)
        assertEquals(VisitOutcome.Normal, visit.outcome)
        assertEquals(1, visit.restAfter)
    }

    @Test
    fun `darts after a checkout or bust are not counted`() {
        val checkout = X01Rules.evaluateDarts(40, listOf(d20, t20, t20), FinishRule.DoubleOut)
        assertEquals(listOf(d20), checkout.darts)
        val bust = X01Rules.evaluateDarts(40, listOf(t20, s20, s20), FinishRule.DoubleOut)
        assertEquals(listOf(t20), bust.darts)
    }

    @Test
    fun `a visit is finished after three darts, a bust or a checkout`() {
        assertFalse(X01Rules.isFinished(X01Rules.evaluateDarts(501, listOf(s20, s20), FinishRule.DoubleOut)))
        assertTrue(X01Rules.isFinished(X01Rules.evaluateDarts(501, listOf(s20, s20, s20), FinishRule.DoubleOut)))
        assertTrue(X01Rules.isFinished(X01Rules.evaluateDarts(40, listOf(d20), FinishRule.DoubleOut)))
        assertTrue(X01Rules.isFinished(X01Rules.evaluateDarts(40, listOf(t20), FinishRule.DoubleOut)))
    }

    @Test
    fun `total of an unreachable score is rejected`() {
        assertEquals(TotalCheck.Rejected(RejectReason.NotReachable), X01Rules.checkTotal(501, 179, FinishRule.DoubleOut))
    }

    @Test
    fun `total above the rest is rejected and points to the bust key`() {
        assertEquals(TotalCheck.Rejected(RejectReason.ExceedsRest), X01Rules.checkTotal(60, 100, FinishRule.DoubleOut))
    }

    @Test
    fun `total leaving 1 is rejected with double out but accepted with single out`() {
        assertEquals(TotalCheck.Rejected(RejectReason.LeavesOne), X01Rules.checkTotal(41, 40, FinishRule.DoubleOut))
        assertTrue(X01Rules.checkTotal(41, 40, FinishRule.SingleOut) is TotalCheck.Accepted)
    }

    @Test
    fun `total reaching zero is a checkout only if the rest can be finished`() {
        val ok = X01Rules.checkTotal(100, 100, FinishRule.DoubleOut) as TotalCheck.Accepted
        assertEquals(VisitOutcome.Checkout, ok.visit.outcome)
        // 159 ist als Summe werfbar (T20, T20, T13), aber kein Checkout.
        assertEquals(TotalCheck.Rejected(RejectReason.CannotFinish), X01Rules.checkTotal(159, 159, FinishRule.DoubleOut))
    }

    @Test
    fun `maxDarts narrows what counts as reachable or finishable, for exercises with fewer than three darts`() {
        // 100 braucht mit höchstens zwei Darts T20/D20, ist also auch dort lösbar (F4).
        assertTrue(X01Rules.checkTotal(100, 100, FinishRule.DoubleOut, maxDarts = 2) is TotalCheck.Accepted)
        // 99 ist als Summe mit zwei Darts werfbar (T19, T14), aber nicht auschecken (kein Doppel dabei).
        assertEquals(
            TotalCheck.Rejected(RejectReason.CannotFinish),
            X01Rules.checkTotal(99, 99, FinishRule.DoubleOut, maxDarts = 2),
        )
        assertTrue(X01Rules.checkTotal(99, 99, FinishRule.DoubleOut, maxDarts = 3) is TotalCheck.Accepted)
    }

    @Test
    fun `an accepted total keeps the darts unknown`() {
        val visit = (X01Rules.checkTotal(501, 100, FinishRule.DoubleOut) as TotalCheck.Accepted).visit
        assertEquals(401, visit.restAfter)
        assertEquals(null, visit.darts)
    }

    @Test
    fun `a bust is impossible when the free darts cannot overshoot or leave 1`() {
        assertFalse(X01Rules.canBust(501, 3, FinishRule.DoubleOut))
        // Rest 100 mit einem Dart: höchstens 60, bleibt über 40.
        assertFalse(X01Rules.canBust(100, 1, FinishRule.DoubleOut))
        assertFalse(X01Rules.canBust(100, 0, FinishRule.DoubleOut))
    }

    @Test
    fun `a bust is possible when the rest is low enough`() {
        assertTrue(X01Rules.canBust(40, 1, FinishRule.DoubleOut))
        assertTrue(X01Rules.canBust(141, 3, FinishRule.DoubleOut))
        // Auch mit Single Out kann man überwerfen: Rest 2 und ein höheres Feld als S2.
        assertTrue(X01Rules.canBust(2, 1, FinishRule.SingleOut))
    }
}
