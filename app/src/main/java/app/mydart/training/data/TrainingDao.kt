package app.mydart.training.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Der beste je erreichte Wert einer Übung samt Zeitpunkt.
 * Nur abgeschlossene Einheiten zählen, abgebrochene nicht (docs/STATISTICS.md).
 */
data class GameRecord(
    val gameId: String,
    val best: Int,
    val achievedAt: Long,
    val unit: String?,
)

@Dao
interface TrainingDao {
    @Insert
    suspend fun insertSession(session: TrainingSession): Long

    @Update
    suspend fun updateSession(session: TrainingSession)

    @Query("SELECT * FROM training_session WHERE id = :id")
    suspend fun session(id: Long): TrainingSession?

    /**
     * Die zuletzt begonnene, noch laufende Einheit. Nach einem Prozessende bietet die App sie
     * zum Fortsetzen an (docs/ACCEPTANCE_TESTS.md, T16).
     */
    @Query("SELECT * FROM training_session WHERE status = 'Running' ORDER BY startedAt DESC LIMIT 1")
    fun observeRunning(): Flow<TrainingSession?>

    @Query("SELECT * FROM training_session WHERE gameId = :gameId AND status = 'Finished' ORDER BY finishedAt DESC LIMIT :limit")
    fun observeFinished(gameId: String, limit: Int): Flow<List<TrainingSession>>

    /**
     * Alle abgeschlossenen Einheiten mit Ergebnis. Der beste Wert je Übung wird nicht hier in SQL
     * gebildet, denn `MAX` passt nicht für Übungen, bei denen weniger besser ist (A6: Dartzahl).
     * Das übernimmt [app.mydart.training.ui.TrainingCatalogViewModel], das den Katalog kennt.
     */
    @Query("SELECT * FROM training_session WHERE status = 'Finished' AND result_value IS NOT NULL")
    fun observeFinishedSessions(): Flow<List<TrainingSession>>

    @Query("SELECT MAX(result_value) FROM training_session WHERE gameId = :gameId AND status = 'Finished'")
    suspend fun bestResultMax(gameId: String): Int?

    @Query("SELECT MIN(result_value) FROM training_session WHERE gameId = :gameId AND status = 'Finished'")
    suspend fun bestResultMin(gameId: String): Int?

    @Insert
    suspend fun insertVisit(visit: TrainingVisit): Long

    @Insert
    suspend fun insertDarts(darts: List<VisitDart>)

    @Query("SELECT * FROM training_visit WHERE session_id = :sessionId ORDER BY position")
    suspend fun visits(sessionId: Long): List<TrainingVisit>

    /** Alle erfassten Einzeldarts einer Einheit, für das Nachrechnen beim Fortsetzen. */
    @Query(
        """
        SELECT d.* FROM visit_dart d
        JOIN training_visit v ON d.visit_id = v.id
        WHERE v.session_id = :sessionId
        ORDER BY v.position, d.position
        """,
    )
    suspend fun dartsOfSession(sessionId: Long): List<VisitDart>

    /** Für die Rücknahme der letzten Aufnahme: die Dartzeilen hängen per Fremdschlüssel daran. */
    @Query("DELETE FROM training_visit WHERE session_id = :sessionId AND position >= :fromPosition")
    suspend fun deleteVisitsFrom(sessionId: Long, fromPosition: Int)

    @Query("SELECT * FROM game_favorite ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<GameFavorite>>

    @Upsert
    suspend fun addFavorite(favorite: GameFavorite)

    @Delete
    suspend fun removeFavorite(favorite: GameFavorite)
}
