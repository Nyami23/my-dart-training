package app.mydart.training.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.mydart.training.MyDartApplication
import app.mydart.training.data.GameRecord
import app.mydart.training.data.SessionStatus
import app.mydart.training.data.TrainingRepository
import app.mydart.training.data.TrainingSession
import app.mydart.training.logic.game.GameCatalog
import app.mydart.training.logic.game.GameClock
import app.mydart.training.logic.game.GameEntry
import app.mydart.training.logic.game.SkillGroup
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Übungskatalog, Favoriten, Rekorde und eine eventuell unterbrochene Einheit. */
data class TrainingCatalogUiState(
    val groups: Map<SkillGroup, List<GameEntry>> = emptyMap(),
    val favoriteIds: List<String> = emptyList(),
    val records: Map<String, GameRecord> = emptyMap(),
    /** Eine Einheit, die noch läuft und zum Fortsetzen angeboten wird (T16). */
    val running: TrainingSession? = null,
) {
    val favorites: List<GameEntry> get() = favoriteIds.mapNotNull(GameCatalog::find)

    /** Rekorde nur zu Übungen, die es im Katalog gibt, zuletzt erreichte zuerst. */
    val recordEntries: List<Pair<GameEntry, GameRecord>>
        get() = records.values
            .sortedByDescending { it.achievedAt }
            .mapNotNull { record -> GameCatalog.find(record.gameId)?.let { it to record } }

    fun isFavorite(gameId: String): Boolean = gameId in favoriteIds
}

/** Versorgt Startseite und Trainingsliste. Hält selbst keinen Spielzustand. */
class TrainingCatalogViewModel(
    private val repository: TrainingRepository,
    private val clock: GameClock = GameClock.System,
) : ViewModel() {

    val state: StateFlow<TrainingCatalogUiState> = combine(
        repository.favorites,
        repository.finishedSessions,
        repository.runningSession,
    ) { favorites, sessions, running ->
        TrainingCatalogUiState(
            groups = GameCatalog.bySkill(),
            favoriteIds = favorites.map { it.gameId },
            records = bestPerGame(sessions),
            running = running,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        TrainingCatalogUiState(groups = GameCatalog.bySkill()),
    )

    /** Beendet eine unterbrochene Einheit, ohne sie zu öffnen. Sie zählt dann nicht als Rekord. */
    fun endRunning(sessionId: Long) {
        viewModelScope.launch {
            repository.session(sessionId)?.let { session ->
                repository.updateSession(
                    session.copy(status = SessionStatus.Aborted, finishedAt = clock.nowMillis()),
                )
            }
        }
    }

    fun toggleFavorite(gameId: String) {
        val favorite = !state.value.isFavorite(gameId)
        viewModelScope.launch { repository.setFavorite(gameId, favorite, clock.nowMillis()) }
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        /**
         * Der beste Wert je Übung, richtungsabhängig (docs/TRAINING_GAMES.md, A6: weniger Darts
         * ist besser). Das kann nicht in SQL stehen, denn nur der Katalog im Code kennt die Richtung.
         */
        private fun bestPerGame(sessions: List<TrainingSession>): Map<String, GameRecord> =
            sessions.groupBy { it.gameId }.mapNotNull { (gameId, played) ->
                val lowerIsBetter = GameCatalog.find(gameId)?.lowerIsBetter ?: false
                val best = played.filter { it.resultValue != null }
                    .let { if (lowerIsBetter) it.minByOrNull { s -> s.resultValue!! } else it.maxByOrNull { s -> s.resultValue!! } }
                    ?: return@mapNotNull null
                gameId to GameRecord(gameId, best.resultValue!!, best.finishedAt ?: 0, best.resultUnit)
            }.toMap()

        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as MyDartApplication
                TrainingCatalogViewModel(application.trainingRepository)
            }
        }
    }
}
