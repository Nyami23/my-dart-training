package app.mydart.training.ui

import app.mydart.training.data.SessionStatus
import app.mydart.training.logic.game.GameClock
import app.mydart.training.logic.game.GameExtras
import app.mydart.training.logic.game.HitCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Ablauf einer Trainingseinheit: Info, Spielen, Pause, Ergebnis und Fortsetzen nach einer
 * Unterbrechung (docs/ACCEPTANCE_TESTS.md, T14 und T16).
 *
 * Gespielt wird A2 mit verkürzter Länge, damit eine Einheit in wenigen Aufnahmen endet.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TrainingSessionViewModelTest {

    /** Stellbare Uhr: So sind Dauer und der Zufalls-Startwert im Test vorhersagbar. */
    private class TestClock(var now: Long = 1_000L) : GameClock {
        override fun nowMillis(): Long = now
    }

    private lateinit var repository: FakeTrainingRepository
    private lateinit var clock: TestClock
    private lateinit var viewModel: TrainingSessionViewModel

    private val state get() = requireNotNull(viewModel.state.value)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeTrainingRepository()
        clock = TestClock()
        // Ohne Wartezeit bucht jede vollständige Aufnahme sofort; das Warten selbst prüft
        // der eigene Test weiter unten.
        viewModel = TrainingSessionViewModel(repository, clock, bookingDelayMillis = 0)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** Öffnet A2 mit sechs Darts, also zwei vollen Aufnahmen. */
    private fun openShortGame() {
        viewModel.open("A2")
        viewModel.setPlannedDarts(6)
        viewModel.startSession()
    }

    private fun enterVisit(vararg categories: HitCategory) {
        categories.forEach(viewModel::pressCategory)
    }

    @Test
    fun `opening an exercise shows its info and settings`() {
        viewModel.open("A2")
        assertEquals("A2", state.entry.id)
        assertEquals(SessionPhase.Info, state.phase)
        assertEquals(20, state.settings.target)
        assertEquals(99, state.settings.plannedDarts)
    }

    @Test
    fun `an unknown exercise opens nothing`() {
        viewModel.open("Z9")
        assertNull(viewModel.state.value)
    }

    @Test
    fun `starting creates a running session and the first visit`() = runTest {
        openShortGame()
        assertEquals(SessionPhase.Playing, state.phase)
        assertEquals(listOf("20"), state.targets)
        assertEquals(3, state.draft.size)
        assertEquals(1, state.visitNumber)

        val session = repository.sessions.value.single()
        assertEquals("A2", session.gameId)
        assertEquals(SessionStatus.Running, session.status)
        // Der Zufalls-Startwert gehört zur Regelkopie, damit ein Fortsetzen dieselbe Folge trifft.
        assertNotNull(session.settings.extra(GameExtras.SEED_KEY))
    }

    @Test
    fun `a full visit is booked and counted`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.LeftNeighbour, HitCategory.Hit)

        assertEquals(2, state.progress.value)
        assertEquals(3, state.progress.dartsThrown)
        assertEquals(2, state.visitNumber)
        // Nach dem Buchen steht eine leere Aufnahme bereit.
        assertTrue(state.draft.all { it == null })

        val visit = repository.visitRows.value.single()
        assertEquals(2, visit.value)
        assertEquals("20", visit.targets)
        assertEquals(3, repository.dartRows.value.size)
    }

    @Test
    fun `an unfinished visit is not booked`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit)

        assertEquals(0, state.progress.dartsThrown)
        assertTrue(repository.visitRows.value.isEmpty())
    }

    @Test
    fun `tapping a dart replaces it instead of adding one`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit)
        viewModel.selectSlot(0)
        viewModel.pressCategory(HitCategory.OtherMiss)

        assertEquals(listOf(HitCategory.OtherMiss, HitCategory.Hit, null), state.draft)
        assertNull(state.selectedSlot)
    }

    @Test
    fun `a complete visit waits before it is booked`() = runTest {
        viewModel = TrainingSessionViewModel(repository, clock, bookingDelayMillis = 10_000)
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit)

        assertTrue(state.bookingPending)
        assertTrue(repository.visitRows.value.isEmpty())

        viewModel.bookNow()
        assertFalse(state.bookingPending)
        assertEquals(3, state.progress.value)
        assertEquals(1, repository.visitRows.value.size)
    }

    @Test
    fun `undo clears a half entered visit first`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit)
        viewModel.undo()

        assertTrue(state.draft.all { it == null })
        assertEquals(0, state.progress.dartsThrown)
    }

    /**
     * B1 im Modus "Fortlaufend" (docs/architecture.md): Das Ziel wechselt schon beim Eintippen,
     * bevor die Aufnahme gebucht wird, und eine Rücknahme der offenen Aufnahme stellt es zurück.
     */
    @Test
    fun `continuous around the clock updates the live target while entering a visit`() = runTest {
        viewModel.open("B1")
        viewModel.setAdvanceMode(GameExtras.ADVANCE_PER_HIT)
        viewModel.startSession()
        assertEquals("1", state.targets.single())

        viewModel.pressCategory(HitCategory.Hit)
        assertEquals("2", state.targets.single())

        viewModel.undo()
        assertEquals("1", state.targets.single())
    }

    @Test
    fun `undo takes back the last booked visit and its darts`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit)
        assertEquals(1, repository.visitRows.value.size)

        viewModel.undo()

        assertEquals(0, state.progress.value)
        assertEquals(1, state.visitNumber)
        assertTrue(repository.visitRows.value.isEmpty())
        assertTrue(repository.dartRows.value.isEmpty())
    }

    @Test
    fun `the last visit ends the session and stores the result`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss)
        clock.now += 60_000
        enterVisit(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss)

        assertEquals(SessionPhase.Result, state.phase)
        assertEquals(3, state.resultValue)
        // Nur gespielte Zeit zählt; sie wird beim Beenden festgehalten.
        assertEquals(60_000, state.playedMillis)

        val session = repository.sessions.value.single()
        assertEquals(SessionStatus.Finished, session.status)
        assertEquals(3, session.resultValue)
        assertEquals("hits", session.resultUnit)
        assertEquals(6, session.dartsThrown)
    }

    @Test
    fun `the error spread is kept for the result`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.LeftNeighbour, HitCategory.RightNeighbour)
        enterVisit(HitCategory.OtherMiss, HitCategory.OtherMiss, HitCategory.Hit)

        val counts = state.categoryCounts()
        assertEquals(2, counts[HitCategory.Hit])
        assertEquals(1, counts[HitCategory.LeftNeighbour])
        assertEquals(1, counts[HitCategory.RightNeighbour])
        assertEquals(2, counts[HitCategory.OtherMiss])
    }

    @Test
    fun `pausing stops the clock and continuing starts it again`() = runTest {
        openShortGame()
        clock.now += 5_000
        viewModel.pause()
        assertEquals(SessionPhase.Paused, state.phase)
        assertEquals(5_000, state.playedMillis)

        // Zeit in der Pause zählt nicht mit.
        clock.now += 100_000
        viewModel.continuePlaying()
        clock.now += 1_000
        viewModel.pause()
        assertEquals(6_000, state.playedMillis)
    }

    @Test
    fun `going back asks before a running session ends`() = runTest {
        openShortGame()
        viewModel.requestExit()

        assertTrue(state.askExit)
        assertEquals(SessionPhase.Paused, state.phase)
        assertEquals(SessionStatus.Running, repository.sessions.value.single().status)
    }

    @Test
    fun `an aborted session stays saved but does not count`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit)
        viewModel.requestExit()
        viewModel.abortSession()

        assertNull(viewModel.state.value)
        val session = repository.sessions.value.single()
        assertEquals(SessionStatus.Aborted, session.status)
        assertNull(session.resultValue)
        // Die gespielte Aufnahme bleibt erhalten.
        assertEquals(1, repository.visitRows.value.size)
    }

    @Test
    fun `a session interrupted by the process is resumed from its visits`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit, HitCategory.OtherMiss)
        val sessionId = repository.sessions.value.single().id

        // Prozessende: ein frisches ViewModel kennt nichts mehr.
        viewModel = TrainingSessionViewModel(repository, clock, bookingDelayMillis = 0)
        viewModel.resumeSession(sessionId)

        assertEquals(SessionPhase.Playing, state.phase)
        assertTrue(state.resumed)
        assertEquals(2, state.progress.value)
        assertEquals(3, state.progress.dartsThrown)
        assertEquals(2, state.visitNumber)
        assertEquals(2, state.categoryCounts()[HitCategory.Hit])

        // Weiterspielen beendet die Einheit, ohne die erste Aufnahme zu verdoppeln.
        enterVisit(HitCategory.Hit, HitCategory.OtherMiss, HitCategory.OtherMiss)
        assertEquals(SessionPhase.Result, state.phase)
        assertEquals(3, state.resultValue)
        assertEquals(2, repository.visitRows.value.size)
        assertEquals(1, repository.sessions.value.size)
    }

    @Test
    fun `the record of earlier sessions is shown and compared`() = runTest {
        openShortGame()
        enterVisit(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit)
        enterVisit(HitCategory.Hit, HitCategory.Hit, HitCategory.Hit)
        assertEquals(6, state.resultValue)
        // Vor der ersten Einheit gab es keinen Rekord.
        assertNull(state.record)

        viewModel.playAgain()
        assertEquals(SessionPhase.Info, state.phase)
        assertEquals(6, state.record)
    }

    @Test
    fun `playing again drops the seed of the finished session`() = runTest {
        openShortGame()
        val firstSeed = repository.sessions.value.single().settings.extra(GameExtras.SEED_KEY)
        viewModel.playAgain()

        assertNull(state.settings.extra(GameExtras.SEED_KEY))
        clock.now += 1
        viewModel.startSession()
        val secondSeed = repository.sessions.value.last().settings.extra(GameExtras.SEED_KEY)
        assertTrue(firstSeed != secondSeed)
    }

    @Test
    fun `the target number can be changed before the start`() = runTest {
        viewModel.open("A2")
        viewModel.setTarget(19)
        viewModel.startSession()

        assertEquals(listOf("19"), state.targets)
        assertEquals(19, repository.sessions.value.single().settings.target)
    }

    // --- Trefferzahl-Eingabe (C1, C5, C7, C10) ---------------------------------------------------

    @Test
    fun `a hit count is booked and counted`() = runTest {
        viewModel.open("C5")
        viewModel.startSession()
        assertEquals(3, state.maxHitCount)

        viewModel.pressHitCount(2)
        assertEquals(2, state.progress.value)
        assertEquals(2, state.visitNumber)
        assertNull(state.hitCountDraft)

        val visit = repository.visitRows.value.single()
        assertEquals(2, visit.value)
        assertEquals(3, visit.dartsThrown)
    }

    @Test
    fun `undo clears a chosen hit count before it is booked`() = runTest {
        viewModel = TrainingSessionViewModel(repository, clock, bookingDelayMillis = 10_000)
        viewModel.open("C5")
        viewModel.startSession()

        viewModel.pressHitCount(1)
        assertEquals(1, state.hitCountDraft)
        viewModel.undo()

        assertNull(state.hitCountDraft)
        assertTrue(repository.visitRows.value.isEmpty())
    }
}
