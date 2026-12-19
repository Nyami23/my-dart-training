package app.mydart.training.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Eine vom Nutzer als Favorit markierte Übung. Nur die ID wird gespeichert, alles Weitere
 * steht im Übungskatalog im Code (docs/architecture.md).
 */
@Entity(tableName = "game_favorite")
data class GameFavorite(
    @PrimaryKey val gameId: String,
    /** Zeitpunkt der Markierung, damit die Startseite die zuletzt markierten zuerst zeigt. */
    val addedAt: Long,
)
