package app.mydart.training.ui

import app.mydart.training.data.SessionStatus
import app.mydart.training.data.TrainingSession
import app.mydart.training.logic.game.GameClock
import app.mydart.training.logic.game.GameSettings
import app.mydart.training.logic.game.SkillGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Übungsliste, Favoriten, Rekorde und das Angebot, eine unterbrochene Einheit fortzusetzen. */
@OptIn(ExperimentalCoroutinesApi::class)
class TrainingCatalogViewModelTest {

    private lateinit var repository: FakeTrainingRepository
    private lateinit var viewModel: TrainingCatalogViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeTrainingRepository()
        viewModel = TrainingCatalogViewModel(repository, GameClock { 5_000L })
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** Sammelt den Zustand einmal, denn der Fluss läuft nur mit Abnehmer. */
    private suspend fun state() = viewModel.state.first()

    @Test
    fun `the exercises are grouped by skill`() = runTest {
        val groups = state().groups
        // A3 und A4 sind seit Issue #9 in A2 aufgegangen (sechs statt acht Einträge).
        assertEquals(6, groups[SkillGroup.Scoring]?.size)
        assertEquals(9, groups[SkillGroup.Doubles]?.size)
        assertEquals(4, groups[SkillGroup.Bull]?.size)
    }

    @Test
    fun `a favorite can be set and removed again`() = runTest {
        assertFalse(state().isFavorite("A2"))

        viewModel.toggleFavorite("A2")
        assertTrue(state().isFavorite("A2"))
        assertEquals(listOf("A2"), state().favorites.map { it.id })

        viewModel.toggleFavorite("A2")
        assertFalse(state().isFavorite("A2"))
    }

    @Test
    fun `only finished sessions produce a record`() = runTest {
        repository.startSession(
            TrainingSession(
                gameId = "A2",
                status = SessionStatus.Aborted,
                startedAt = 1,
                finishedAt = 2,
                settings = GameSettings(),
                resultValue = 90,
            ),
        )
        assertTrue(state().records.isEmpty())

        repository.startSession(
            TrainingSession(
                gameId = "A2",
                status = SessionStatus.Finished,
                startedAt = 3,
                finishedAt = 4,
                settings = GameSettings(),
                resultValue = 55,
                resultUnit = "hits",
            ),
        )
        assertEquals(55, state().records["A2"]?.best)
    }

    @Test
    fun `A6 records the fewest darts, not the most`() = runTest {
        repository.startSession(
            TrainingSession(
                gameId = "A6", status = SessionStatus.Finished, startedAt = 1, finishedAt = 2,
                settings = GameSettings(), resultValue = 120, resultUnit = "darts",
            ),
        )
        repository.startSession(
            TrainingSession(
                gameId = "A6", status = SessionStatus.Finished, startedAt = 3, finishedAt = 4,
                settings = GameSettings(), resultValue = 90, resultUnit = "darts",
            ),
        )
        assertEquals(90, state().records["A6"]?.best)
    }

    @Test
    fun `a running session is offered to continue`() = runTest {
        val id = repository.startSession(
            TrainingSession(gameId = "A2", startedAt = 1, settings = GameSettings()),
        )
        assertEquals(id, state().running?.id)

        viewModel.endRunning(id)
        assertNull(state().running)
        assertEquals(SessionStatus.Aborted, repository.sessions.value.single().status)
    }
}
