package app.mydart.training.data

import app.mydart.training.logic.game.VisitInput
import kotlinx.coroutines.flow.Flow

/**
 * Zugriff auf Trainingseinheiten, Aufnahmen und Favoriten.
 * Als Schnittstelle, damit ViewModels ohne Datenbank testbar sind.
 */
interface TrainingRepository {
    /** Die zuletzt begonnene Einheit, die noch läuft. Null, wenn keine offen ist. */
    val runningSession: Flow<TrainingSession?>

    /** Alle abgeschlossenen Einheiten mit Ergebnis, roh: Die Richtung je Übung kennt die UI-Schicht. */
    val finishedSessions: Flow<List<TrainingSession>>

    val favorites: Flow<List<GameFavorite>>

    suspend fun session(id: Long): TrainingSession?

    suspend fun visits(sessionId: Long): List<TrainingVisit>

    /** Die gespeicherten Aufnahmen als Eingaben, zum Nachrechnen einer unterbrochenen Einheit. */
    suspend fun recordedInputs(sessionId: Long): List<VisitInput>

    suspend fun startSession(session: TrainingSession): Long

    /** Speichert eine Aufnahme samt der bekannten Einzeldarts. */
    suspend fun addVisit(visit: TrainingVisit, darts: List<VisitDart>)

    /** Nimmt alle Aufnahmen ab dieser Position zurück. Die Darts hängen per Fremdschlüssel daran. */
    suspend fun removeVisitsFrom(sessionId: Long, fromPosition: Int)

    suspend fun updateSession(session: TrainingSession)

    /** [lowerIsBetter] entscheidet, ob der niedrigste oder höchste Wert der Rekord ist (A6). */
    suspend fun bestResult(gameId: String, lowerIsBetter: Boolean): Int?

    suspend fun setFavorite(gameId: String, favorite: Boolean, now: Long)
}

class RoomTrainingRepository(private val dao: TrainingDao) : TrainingRepository {
    override val runningSession: Flow<TrainingSession?> = dao.observeRunning()

    override val finishedSessions: Flow<List<TrainingSession>> = dao.observeFinishedSessions()

    override val favorites: Flow<List<GameFavorite>> = dao.observeFavorites()

    override suspend fun session(id: Long): TrainingSession? = dao.session(id)

    override suspend fun visits(sessionId: Long): List<TrainingVisit> = dao.visits(sessionId)

    override suspend fun recordedInputs(sessionId: Long): List<VisitInput> {
        val dartsByVisit = dao.dartsOfSession(sessionId).groupBy { it.visitId }
        return dao.visits(sessionId).map { visit ->
            VisitMapping.toInput(visit, dartsByVisit[visit.id].orEmpty())
        }
    }

    override suspend fun startSession(session: TrainingSession): Long = dao.insertSession(session)

    override suspend fun addVisit(visit: TrainingVisit, darts: List<VisitDart>) {
        val visitId = dao.insertVisit(visit)
        if (darts.isNotEmpty()) {
            dao.insertDarts(darts.map { it.copy(visitId = visitId) })
        }
    }

    override suspend fun removeVisitsFrom(sessionId: Long, fromPosition: Int) =
        dao.deleteVisitsFrom(sessionId, fromPosition)

    override suspend fun updateSession(session: TrainingSession) = dao.updateSession(session)

    override suspend fun bestResult(gameId: String, lowerIsBetter: Boolean): Int? =
        if (lowerIsBetter) dao.bestResultMin(gameId) else dao.bestResultMax(gameId)

    override suspend fun setFavorite(gameId: String, favorite: Boolean, now: Long) {
        if (favorite) {
            dao.addFavorite(GameFavorite(gameId, now))
        } else {
            dao.removeFavorite(GameFavorite(gameId, now))
        }
    }
}
