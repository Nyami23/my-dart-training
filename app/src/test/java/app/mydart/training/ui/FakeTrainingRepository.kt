package app.mydart.training.ui

import app.mydart.training.data.GameFavorite
import app.mydart.training.data.GameRecord
import app.mydart.training.data.SessionStatus
import app.mydart.training.data.TrainingRepository
import app.mydart.training.data.TrainingSession
import app.mydart.training.data.TrainingVisit
import app.mydart.training.data.VisitDart
import app.mydart.training.data.VisitMapping
import app.mydart.training.logic.game.VisitInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Speicher im Arbeitsspeicher statt Room. Er verhält sich wie die echte Datenbank in dem, worauf
 * die ViewModels sich verlassen: fortlaufende Schlüssel und Löschen der Darts mit ihrer Aufnahme.
 */
class FakeTrainingRepository : TrainingRepository {

    val sessions = MutableStateFlow<List<TrainingSession>>(emptyList())
    val visitRows = MutableStateFlow<List<TrainingVisit>>(emptyList())
    val dartRows = MutableStateFlow<List<VisitDart>>(emptyList())
    private val favoriteRows = MutableStateFlow<List<GameFavorite>>(emptyList())

    private var nextSessionId = 1L
    private var nextVisitId = 1L

    override val runningSession: Flow<TrainingSession?> =
        sessions.map { list -> list.lastOrNull { it.status == SessionStatus.Running } }

    override val records: Flow<List<GameRecord>> = sessions.map { list ->
        list.filter { it.status == SessionStatus.Finished && it.resultValue != null }
            .groupBy { it.gameId }
            .map { (gameId, played) ->
                val best = played.maxBy { it.resultValue!! }
                GameRecord(gameId, best.resultValue!!, best.finishedAt ?: 0, best.resultUnit)
            }
    }

    override val favorites: Flow<List<GameFavorite>> = favoriteRows

    override suspend fun session(id: Long): TrainingSession? = sessions.value.firstOrNull { it.id == id }

    override suspend fun visits(sessionId: Long): List<TrainingVisit> =
        visitRows.value.filter { it.sessionId == sessionId }.sortedBy { it.position }

    override suspend fun recordedInputs(sessionId: Long): List<VisitInput> {
        val byVisit = dartRows.value.groupBy { it.visitId }
        return visits(sessionId).map { VisitMapping.toInput(it, byVisit[it.id].orEmpty()) }
    }

    override suspend fun startSession(session: TrainingSession): Long {
        val id = nextSessionId++
        sessions.value = sessions.value + session.copy(id = id)
        return id
    }

    override suspend fun addVisit(visit: TrainingVisit, darts: List<VisitDart>) {
        val id = nextVisitId++
        visitRows.value = visitRows.value + visit.copy(id = id)
        dartRows.value = dartRows.value + darts.map { it.copy(visitId = id) }
    }

    override suspend fun removeVisitsFrom(sessionId: Long, fromPosition: Int) {
        val removed = visitRows.value.filter { it.sessionId == sessionId && it.position >= fromPosition }
        val removedIds = removed.map { it.id }.toSet()
        visitRows.value = visitRows.value - removed.toSet()
        dartRows.value = dartRows.value.filterNot { it.visitId in removedIds }
    }

    override suspend fun updateSession(session: TrainingSession) {
        sessions.value = sessions.value.map { if (it.id == session.id) session else it }
    }

    override suspend fun bestResult(gameId: String): Int? = sessions.value
        .filter { it.gameId == gameId && it.status == SessionStatus.Finished }
        .mapNotNull { it.resultValue }
        .maxOrNull()

    override suspend fun setFavorite(gameId: String, favorite: Boolean, now: Long) {
        favoriteRows.value = if (favorite) {
            favoriteRows.value.filterNot { it.gameId == gameId } + GameFavorite(gameId, now)
        } else {
            favoriteRows.value.filterNot { it.gameId == gameId }
        }
    }
}
