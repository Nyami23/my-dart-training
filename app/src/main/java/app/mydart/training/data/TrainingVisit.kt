package app.mydart.training.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Eine Aufnahme (bis zu drei Darts) innerhalb einer Einheit.
 *
 * Reale und gewertete Dartzahl stehen getrennt: Bei einem Bust mit begrenztem Budget verfallen
 * Restplätze, geworfen wurde trotzdem (docs/TRAINING_GAMES.md, Abschnitt F "Gültigkeit").
 * Bei A2 ist die letzte Aufnahme nur ein Dart lang.
 */
@Entity(
    tableName = "training_visit",
    foreignKeys = [
        ForeignKey(
            entity = TrainingSession::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("session_id")],
)
data class TrainingVisit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "session_id") val sessionId: Long,
    /** Laufende Nummer ab 0, damit der Verlauf ohne Zeitstempel in der richtigen Reihenfolge steht. */
    val position: Int,
    /** Die Ziele dieser Aufnahme in Kurzform, etwa "20" oder "T20,T19,Bull". Leer, wenn frei. */
    val targets: String = "",
    /** Welche Eingabeart der Spieler benutzt hat, siehe [app.mydart.training.logic.game.InputKind]. */
    @ColumnInfo(name = "input_kind") val inputKind: String,
    @ColumnInfo(name = "darts_thrown") val dartsThrown: Int,
    /** Gewertete Darts. Weicht von [dartsThrown] ab, wenn Würfe nach Spielende nicht zählen. */
    @ColumnInfo(name = "darts_counted") val dartsCounted: Int,
    /** Das Ergebnis der Aufnahme in der Maßeinheit der Übung, etwa Treffer oder Punkte. */
    @ColumnInfo(name = "visit_value") val value: Int,
    /** Nur bei Übungen mit Rest gesetzt (A6, A11, C9, Kategorie F). */
    @ColumnInfo(name = "rest_before") val restBefore: Int? = null,
    @ColumnInfo(name = "rest_after") val restAfter: Int? = null,
    val bust: Boolean = false,
    /** Darts, die erkennbar auf ein Doppel gezielt haben. Grundlage für C6 (docs/STATISTICS.md). */
    @ColumnInfo(name = "double_attempts") val doubleAttempts: Int = 0,
)

/**
 * Ein einzelner Dart, soweit bekannt. Optional: Bei Gesamtscore-Eingabe entstehen keine Zeilen,
 * denn aus einer Summe lassen sich keine Felder ableiten (docs/ACCEPTANCE_TESTS.md, T17).
 *
 * Ziel und Treffer stehen nebeneinander, damit die Schwächenmodule B8, C6 und D6 später zählen
 * können, wie oft ein Feld angespielt und wie oft es getroffen wurde.
 */
@Entity(
    tableName = "visit_dart",
    foreignKeys = [
        ForeignKey(
            entity = TrainingVisit::class,
            parentColumns = ["id"],
            childColumns = ["visit_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("visit_id")],
)
data class VisitDart(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "visit_id") val visitId: Long,
    /** Platz innerhalb der Aufnahme, 0 bis 2. */
    val position: Int,
    /** Angespieltes Segment, 25 für Bull. Null, wenn die Übung kein festes Ziel vorgibt. */
    @ColumnInfo(name = "target_segment") val targetSegment: Int? = null,
    /** Verlangter Ring: 1 Single, 2 Doppel, 3 Triple. Null, wenn jeder Ring zählt. */
    @ColumnInfo(name = "target_multiplier") val targetMultiplier: Int? = null,
    /** Grobe Einordnung des Wurfs, siehe [app.mydart.training.logic.game.HitCategory]. */
    val category: String,
    /** Tatsächlich getroffenes Feld, falls erfasst. Bei Kategorie-Eingabe bleibt es leer. */
    @ColumnInfo(name = "hit_segment") val hitSegment: Int? = null,
    @ColumnInfo(name = "hit_multiplier") val hitMultiplier: Int? = null,
)
