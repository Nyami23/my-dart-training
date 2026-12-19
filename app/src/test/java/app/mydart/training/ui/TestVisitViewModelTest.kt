package app.mydart.training.ui

import app.mydart.training.logic.DartField
import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.VisitOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Eingabe einer Aufnahme im Testbildschirm: Darts, Gesamtscore, Ersetzen, Automatisch-Buchen und
 * Zurücknehmen. Die Zeit läuft über einen künstlichen Zeitgeber, damit "3 Sekunden" sofort vergehen.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TestVisitViewModelTest {

    private val scheduler = TestCoroutineScheduler()
    private lateinit var viewModel: TestVisitViewModel

    private val state get() = viewModel.state.value

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
        viewModel = TestVisitViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun pass(millis: Long) {
        scheduler.advanceTimeBy(millis)
        scheduler.runCurrent()
    }

    /** Schaltet auf Einzeldarts. Voreingestellt ist der Gesamtscore. */
    private fun useDarts() = viewModel.setMode(InputMode.Darts)

    /** Wirft T20, S5, S19 (84 Punkte), die Aufnahme der Abnahme T14. */
    private fun throwT20S5S19() {
        useDarts()
        viewModel.toggleMultiplier(Multiplier.Triple)
        viewModel.pressNumber(20)
        viewModel.pressNumber(5)
        viewModel.pressNumber(19)
    }

    /** Bucht Gesamtscores nacheinander, um den Rest auf einen Wert für den Test zu bringen. */
    private fun bookTotals(vararg totals: Int) {
        viewModel.setMode(InputMode.Total)
        totals.forEach { total ->
            total.toString().forEach { viewModel.typeDigit(it.digitToInt()) }
            viewModel.confirmTotal()
        }
        viewModel.setMode(InputMode.Darts)
    }

    @Test
    fun `T14 three darts add up to 84, replacing the second dart gives 99, one visit is stored, undo restores the start`() {
        throwT20S5S19()
        assertEquals(84, state.draftVisit.score)

        viewModel.selectSlot(1)
        viewModel.pressNumber(20)
        assertEquals(99, state.draftVisit.score)
        assertEquals(listOf("T20", "S20", "S19"), state.draft.map { it.label })

        pass(3_000)
        assertEquals(1, state.history.size)
        assertEquals(99, state.history.single().score)
        assertEquals(402, state.rest)

        viewModel.undo()
        assertTrue(state.history.isEmpty())
        assertEquals(501, state.rest)
    }

    @Test
    fun `a finished visit is booked only after the correction time`() {
        throwT20S5S19()
        pass(2_999)
        assertTrue(state.history.isEmpty())
        pass(1)
        assertEquals(1, state.history.size)
        assertTrue(state.draft.isEmpty())
    }

    @Test
    fun `the total score mode is preselected`() {
        assertEquals(InputMode.Total, state.mode)
        // Ohne Umschalten bewirken die Zahlentasten der Einzeldarteingabe nichts.
        viewModel.pressNumber(20)
        assertTrue(state.draft.isEmpty())
    }

    @Test
    fun `an unfinished visit is never booked on its own`() {
        useDarts()
        viewModel.pressNumber(20)
        viewModel.pressNumber(19)
        pass(60_000)
        assertTrue(state.history.isEmpty())
        assertEquals(2, state.draft.size)
    }

    @Test
    fun `replacing a dart restarts the correction time`() {
        throwT20S5S19()
        pass(2_000)
        viewModel.selectSlot(0)
        viewModel.pressNumber(1)
        pass(2_999)
        assertTrue(state.history.isEmpty())
        pass(1)
        assertEquals(1, state.history.size)
    }

    @Test
    fun `a selected dart holds the booking until a replacement or deselect`() {
        throwT20S5S19()
        viewModel.selectSlot(0)
        pass(60_000)
        assertTrue(state.history.isEmpty())
        viewModel.selectSlot(0)
        pass(3_000)
        assertEquals(1, state.history.size)
    }

    @Test
    fun `book now skips the waiting time`() {
        throwT20S5S19()
        viewModel.bookNow()
        assertEquals(1, state.history.size)
        pass(10_000)
        assertEquals(1, state.history.size)
    }

    @Test
    fun `the double and triple keys apply to one dart only`() {
        useDarts()
        viewModel.toggleMultiplier(Multiplier.Double)
        viewModel.pressNumber(16)
        viewModel.pressNumber(16)
        assertEquals(listOf(DartField.double(16), DartField.single(16)), state.draft)
        assertEquals(Multiplier.Single, state.multiplier)
    }

    @Test
    fun `pressing the same multiplier key again switches back to single`() {
        useDarts()
        viewModel.toggleMultiplier(Multiplier.Triple)
        viewModel.toggleMultiplier(Multiplier.Triple)
        assertEquals(Multiplier.Single, state.multiplier)
    }

    @Test
    fun `bull keys and miss enter their fields`() {
        useDarts()
        viewModel.pressOuterBull()
        viewModel.pressBull()
        viewModel.pressMiss()
        assertEquals(listOf(DartField.OUTER_BULL, DartField.BULL, DartField.MISS), state.draft)
        assertEquals(75, state.draftVisit.score)
    }

    @Test
    fun `undo clears the running visit first, then takes back booked visits one by one`() {
        throwT20S5S19()
        viewModel.bookNow()
        viewModel.pressNumber(20)

        viewModel.undo()
        assertTrue(state.draft.isEmpty())
        assertEquals(1, state.history.size)

        viewModel.undo()
        assertTrue(state.history.isEmpty())
        assertEquals(501, state.rest)
    }

    @Test
    fun `undo works after the visit was booked automatically`() {
        throwT20S5S19()
        pass(3_000)
        viewModel.undo()
        assertTrue(state.history.isEmpty())
        assertEquals(501, state.rest)
    }

    @Test
    fun `an overthrow is detected and booked as a bust that keeps the rest`() {
        bookTotals(180, 180) // Rest 141
        viewModel.toggleMultiplier(Multiplier.Triple)
        viewModel.pressNumber(20)
        viewModel.toggleMultiplier(Multiplier.Triple)
        viewModel.pressNumber(20)
        viewModel.toggleMultiplier(Multiplier.Triple)
        viewModel.pressNumber(20)
        assertEquals(VisitOutcome.Bust, state.draftVisit.outcome)

        pass(3_000)
        assertEquals(VisitOutcome.Bust, state.history.last().outcome)
        assertEquals(141, state.rest)
    }

    @Test
    fun `no more darts are accepted after a bust`() {
        bookTotals(180, 180, 101) // Rest 40
        viewModel.toggleMultiplier(Multiplier.Triple)
        viewModel.pressNumber(20)
        viewModel.pressNumber(1)
        assertEquals(1, state.draft.size)
    }

    @Test
    fun `replacing a dart so that the visit ends earlier drops the later darts`() {
        bookTotals(180, 180, 101) // Rest 40
        viewModel.pressNumber(1)
        viewModel.pressNumber(1)
        viewModel.pressNumber(1)
        viewModel.selectSlot(0)
        viewModel.toggleMultiplier(Multiplier.Triple)
        viewModel.pressNumber(20)
        assertEquals(listOf(DartField.triple(20)), state.draft)
        assertEquals(VisitOutcome.Bust, state.draftVisit.outcome)
    }

    @Test
    fun `a checkout with a double is booked as a checkout`() {
        bookTotals(180, 180, 101) // Rest 40
        viewModel.toggleMultiplier(Multiplier.Double)
        viewModel.pressNumber(20)
        assertEquals(VisitOutcome.Checkout, state.draftVisit.outcome)
        pass(3_000)
        assertEquals(0, state.rest)
        assertEquals(VisitOutcome.Checkout, state.history.last().outcome)
    }

    @Test
    fun `the bust key is rejected when no bust is possible`() {
        useDarts()
        viewModel.pressBust()
        assertEquals(RejectReason.BustNotPossible, state.error)
        assertFalse(state.draftBust)
        assertFalse(state.bustPossible)
    }

    @Test
    fun `the bust key ends the visit as a bust when it is possible`() {
        bookTotals(180, 180) // Rest 141
        assertTrue(state.bustPossible)
        viewModel.pressBust()
        pass(3_000)
        assertEquals(VisitOutcome.Bust, state.history.last().outcome)
        assertEquals(141, state.rest)
    }

    @Test
    fun `total score is typed with digits, confirmed and lowers the rest`() {
        viewModel.setMode(InputMode.Total)
        viewModel.typeDigit(1)
        viewModel.typeDigit(0)
        viewModel.typeDigit(0)
        viewModel.confirmTotal()
        assertEquals(401, state.rest)
        assertEquals("", state.totalText)
        assertNull(state.history.single().darts)
    }

    @Test
    fun `total input allows at most three digits and replaces a leading zero`() {
        viewModel.setMode(InputMode.Total)
        listOf(1, 2, 3, 4).forEach(viewModel::typeDigit)
        assertEquals("123", state.totalText)
        viewModel.deleteDigit()
        assertEquals("12", state.totalText)

        viewModel.undo()
        viewModel.typeDigit(0)
        viewModel.typeDigit(5)
        assertEquals("5", state.totalText)
    }

    @Test
    fun `an impossible total is rejected with a reason and the input stays`() {
        viewModel.setMode(InputMode.Total)
        listOf(1, 7, 9).forEach(viewModel::typeDigit)
        viewModel.confirmTotal()
        assertEquals(RejectReason.NotReachable, state.error)
        assertEquals("179", state.totalText)
        assertTrue(state.history.isEmpty())
    }

    @Test
    fun `a total above the rest is rejected`() {
        bookTotals(180, 180) // Rest 141
        viewModel.setMode(InputMode.Total)
        listOf(1, 4, 2).forEach(viewModel::typeDigit)
        viewModel.confirmTotal()
        assertEquals(RejectReason.ExceedsRest, state.error)
        assertEquals(141, state.rest)
    }

    @Test
    fun `a total that exactly finishes the rest is a checkout`() {
        bookTotals(180, 180, 101) // Rest 40
        viewModel.setMode(InputMode.Total)
        listOf(4, 0).forEach(viewModel::typeDigit)
        viewModel.confirmTotal()
        assertEquals(VisitOutcome.Checkout, state.history.last().outcome)
        assertEquals(0, state.rest)
    }

    @Test
    fun `the bust key books a bust in total mode`() {
        bookTotals(180, 180) // Rest 141
        viewModel.setMode(InputMode.Total)
        viewModel.pressBust()
        assertEquals(VisitOutcome.Bust, state.history.last().outcome)
        assertEquals(141, state.rest)
    }

    @Test
    fun `switching the input mode drops a half finished visit`() {
        useDarts()
        viewModel.pressNumber(20)
        viewModel.setMode(InputMode.Total)
        assertTrue(state.draft.isEmpty())
        viewModel.setMode(InputMode.Darts)
        assertTrue(state.draft.isEmpty())
    }

    @Test
    fun `changing the finish rule starts over`() {
        bookTotals(100)
        viewModel.setRule(FinishRule.SingleOut)
        assertTrue(state.history.isEmpty())
        assertEquals(FinishRule.SingleOut, state.rule)
        assertEquals(501, state.rest)
    }

    @Test
    fun `restart keeps the rule but clears the visits`() {
        viewModel.setRule(FinishRule.SingleOut)
        bookTotals(100)
        viewModel.restart()
        assertTrue(state.history.isEmpty())
        assertEquals(FinishRule.SingleOut, state.rule)
    }
}
