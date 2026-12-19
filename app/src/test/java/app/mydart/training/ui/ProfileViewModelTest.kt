package app.mydart.training.ui

import app.mydart.training.data.Hand
import app.mydart.training.data.Profile
import app.mydart.training.data.ProfileRepository
import app.mydart.training.data.StartLevel
import app.mydart.training.logic.NicknameCheck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * ViewModel für Ersteinrichtung, Profil und Einstellungen, getestet mit einem Speicher im Arbeitsspeicher.
 * Der "Neustart" wird nachgebildet, indem ein zweites ViewModel auf denselben Speicher schaut.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private class FakeProfileRepository(initial: Profile? = null) : ProfileRepository {
        val stored = MutableStateFlow(initial)
        override val profile: Flow<Profile?> = stored
        override suspend fun save(profile: Profile) {
            stored.value = profile
        }
    }

    private lateinit var repository: FakeProfileRepository
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeProfileRepository()
        viewModel = ProfileViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun profileNow(): Profile = (viewModel.state.value as ProfileUiState.Ready).profile

    @Test
    fun `fresh install needs the setup`() {
        assertEquals(ProfileUiState.NeedsSetup, viewModel.state.value)
    }

    @Test
    fun `completing the setup stores the profile and trims the name`() {
        val check = viewModel.completeSetup("  Julia ", Hand.Left, StartLevel.Intermediate)

        assertEquals(NicknameCheck.Ok, check)
        assertEquals(
            Profile(
                nickname = "Julia",
                throwingHand = Hand.Left,
                layoutHand = Hand.Left,
                startLevel = StartLevel.Intermediate,
            ),
            profileNow(),
        )
    }

    @Test
    fun `setup with an empty name saves nothing`() {
        val check = viewModel.completeSetup("  ", Hand.Right, StartLevel.Beginner)

        assertEquals(NicknameCheck.Empty, check)
        assertNull(repository.stored.value)
        assertEquals(ProfileUiState.NeedsSetup, viewModel.state.value)
    }

    @Test
    fun `skipping the setup stores default values`() {
        viewModel.skipSetup()

        assertEquals(Profile(), profileNow())
    }

    @Test
    fun `profile is unchanged after a restart`() {
        viewModel.completeSetup("Julia", Hand.Right, StartLevel.Experienced)
        viewModel.toggleDouble(16)

        val afterRestart = ProfileViewModel(repository)

        assertEquals(viewModel.state.value, afterRestart.state.value)
    }

    @Test
    fun `an invalid new name keeps the last valid name`() {
        viewModel.completeSetup("Julia", Hand.Right, StartLevel.Beginner)

        assertEquals(NicknameCheck.Empty, viewModel.updateNickname(""))

        assertEquals("Julia", profileNow().nickname)
    }

    @Test
    fun `a valid new name replaces the old one`() {
        viewModel.completeSetup("Julia", Hand.Right, StartLevel.Beginner)

        assertEquals(NicknameCheck.Ok, viewModel.updateNickname("Jule"))

        assertEquals("Jule", profileNow().nickname)
    }

    @Test
    fun `throwing hand and layout hand can differ`() {
        viewModel.completeSetup("Julia", Hand.Right, StartLevel.Beginner)

        viewModel.updateLayoutHand(Hand.Left)

        assertEquals(Hand.Right, profileNow().throwingHand)
        assertEquals(Hand.Left, profileNow().layoutHand)
    }

    @Test
    fun `toggling a double twice removes it again`() {
        viewModel.skipSetup()

        viewModel.toggleDouble(16)
        viewModel.toggleDouble(8)
        assertEquals("8,16", profileNow().preferredDoubles)

        viewModel.toggleDouble(16)
        assertEquals("8", profileNow().preferredDoubles)
    }

    @Test
    fun `switches are stored`() {
        viewModel.skipSetup()

        viewModel.updateFinishHelp(false)
        viewModel.updateConcentrationMode(true)
        viewModel.updateCountdownSound(false)

        assertTrue(!profileNow().finishHelp)
        assertTrue(profileNow().concentrationMode)
        assertTrue(!profileNow().countdownSound)
    }

    @Test
    fun `changes before the setup are ignored`() {
        viewModel.updateFinishHelp(false)

        assertNull(repository.stored.value)
    }
}
