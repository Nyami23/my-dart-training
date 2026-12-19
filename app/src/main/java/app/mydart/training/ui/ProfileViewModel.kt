package app.mydart.training.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.mydart.training.MyDartApplication
import app.mydart.training.data.Hand
import app.mydart.training.data.Profile
import app.mydart.training.data.ProfileRepository
import app.mydart.training.data.StartLevel
import app.mydart.training.logic.NicknameCheck
import app.mydart.training.logic.NicknameRules
import app.mydart.training.logic.PreferredDoubles
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Was die Oberfläche vom Profil weiß. */
sealed interface ProfileUiState {
    /** Die Datenbank wird noch gelesen. Kurz genug, um nichts anzuzeigen. */
    data object Loading : ProfileUiState

    /** Erster Start: Es gibt noch kein Profil. */
    data object NeedsSetup : ProfileUiState

    data class Ready(val profile: Profile) : ProfileUiState
}

/** Verwaltet Ersteinrichtung, Profil und Einstellungen. Jede Änderung wird sofort gespeichert. */
class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

    // Eagerly statt WhileSubscribed: Die Datenmenge ist winzig, und so ist der Zustand
    // sofort da, auch wenn der Bildschirm kurz nicht beobachtet.
    val state: StateFlow<ProfileUiState> = repository.profile
        .map { profile -> if (profile == null) ProfileUiState.NeedsSetup else ProfileUiState.Ready(profile) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ProfileUiState.Loading)

    /** Legt das Profil an. Bei ungültigem Namen wird nichts gespeichert, der Grund kommt zurück. */
    fun completeSetup(nickname: String, throwingHand: Hand, startLevel: StartLevel): NicknameCheck {
        val check = NicknameRules.check(nickname)
        if (check == NicknameCheck.Ok) {
            save(
                Profile(
                    nickname = NicknameRules.clean(nickname),
                    throwingHand = throwingHand,
                    // Wer links wirft, bedient meist auch links. Änderbar im Profil.
                    layoutHand = throwingHand,
                    startLevel = startLevel,
                ),
            )
        }
        return check
    }

    /** Die Ersteinrichtung ist überspringbar. Es gelten Standardwerte, der Name bleibt leer. */
    fun skipSetup() = save(Profile())

    /** Ändert den Namen nur, wenn er gültig ist. So bleibt der letzte gültige Name erhalten. */
    fun updateNickname(nickname: String): NicknameCheck {
        val check = NicknameRules.check(nickname)
        if (check == NicknameCheck.Ok) change { it.copy(nickname = NicknameRules.clean(nickname)) }
        return check
    }

    fun updateThrowingHand(hand: Hand) = change { it.copy(throwingHand = hand) }

    fun updateLayoutHand(hand: Hand) = change { it.copy(layoutHand = hand) }

    fun updateStartLevel(level: StartLevel) = change { it.copy(startLevel = level) }

    fun toggleDouble(double: Int) = change { profile ->
        val current = PreferredDoubles.decode(profile.preferredDoubles)
        val updated = if (double in current) current - double else current + double
        profile.copy(preferredDoubles = PreferredDoubles.encode(updated))
    }

    fun updateFinishHelp(enabled: Boolean) = change { it.copy(finishHelp = enabled) }

    fun updateConcentrationMode(enabled: Boolean) = change { it.copy(concentrationMode = enabled) }

    fun updateCountdownSound(enabled: Boolean) = change { it.copy(countdownSound = enabled) }

    private fun change(transform: (Profile) -> Profile) {
        val current = (state.value as? ProfileUiState.Ready)?.profile ?: return
        save(transform(current))
    }

    private fun save(profile: Profile) {
        viewModelScope.launch { repository.save(profile) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as MyDartApplication
                ProfileViewModel(application.profileRepository)
            }
        }
    }
}
