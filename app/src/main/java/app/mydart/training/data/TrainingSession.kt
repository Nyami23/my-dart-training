package app.mydart.training.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import app.mydart.training.logic.game.GameSettings

/**
 * Stand einer Trainingseinheit.
 *
 * `Running` bleibt nach einem Prozessende bestehen und wird beim nächsten Start angeboten
 * (docs/ACCEPTANCE_TESTS.md, T16). `Aborted` zählt nicht für Rekorde.
 */
enum class SessionStatus { Running, Finished, Aborted }

/**
 * Eine gespielte oder laufende Trainingseinheit.
 *
 * `gameId` ist eine Spiel-ID aus docs/TRAINING_GAMES.md, etwa "A2". Sie wird als Text gespeichert,
 * damit alte Einheiten lesbar bleiben, wenn der Katalog im Code wächst.
 */
@Entity(tableName = "training_session")
data class TrainingSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: String,
    val status: SessionStatus = SessionStatus.Running,
    /** Zeitpunkte als Millisekunden seit 1970, damit keine Zeitzone mitgespeichert werden muss. */
    val startedAt: Long,
    val finishedAt: Long? = null,
    /** Reine Spielzeit ohne Pausen, für die Dauer in der Auswertung. */
    val playedMillis: Long = 0,
    @Embedded(prefix = "set_") val settings: GameSettings = GameSettings(),
    /**
     * Das Ergebnis der Übung in ihrer eigenen Maßeinheit, etwa Treffer bei A2 oder Punkte bei A5.
     * Null, solange die Einheit läuft. Die Bedeutung steht in [resultUnit].
     */
    @ColumnInfo(name = "result_value") val resultValue: Int? = null,
    @ColumnInfo(name = "result_unit") val resultUnit: String? = null,
    /** Tatsächlich geworfene Darts. Getrennt vom Ergebnis, weil beides unterschiedlich zählt. */
    @ColumnInfo(name = "darts_thrown") val dartsThrown: Int = 0,
)
