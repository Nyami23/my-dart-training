package app.mydart.training.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Wurfhand bzw. Seite für das Bedienlayout. */
enum class Hand { Left, Right }

/**
 * Vom Nutzer gewähltes Startniveau (docs/REQUIREMENTS.md, "Verbindlicher Umfang").
 *
 * Vorschlag, keine offizielle Einstufung: Die Spezifikation nennt keine Leistungsstufen,
 * deshalb gibt es bewusst nur drei grobe Wahlmöglichkeiten ohne Zahlen. Später messen
 * Leistungsdaten das tatsächliche Niveau (docs/STATISTICS.md).
 */
enum class StartLevel { Beginner, Intermediate, Experienced }

/**
 * Das lokale Hauptprofil samt Einstellungen. Pro Installation gibt es genau eine Zeile.
 *
 * Profil und Einstellungen liegen in einer Tabelle, damit die spätere Sicherung (0.10.0) mit
 * einer Datenbankdatei einen konsistenten Stand bekommt. Die App-Sprache speichert Android selbst.
 * Die Doppel sind als Text gespeichert, siehe [app.mydart.training.logic.PreferredDoubles].
 */
@Entity(tableName = "profile")
data class Profile(
    @PrimaryKey val id: Int = SINGLE_PROFILE_ID,
    val nickname: String = "",
    val throwingHand: Hand = Hand.Right,
    /** Seite der Eingabetasten. Getrennt von der Wurfhand, weil UI_UX.md beides getrennt aufführt. */
    val layoutHand: Hand = Hand.Right,
    val startLevel: StartLevel = StartLevel.Beginner,
    val preferredDoubles: String = "",
    val finishHelp: Boolean = true,
    val concentrationMode: Boolean = false,
    /** Ton der letzten zehn Sekunden eines Zeitspiels, die einzige erlaubte Tonausgabe (UI_UX.md). */
    val countdownSound: Boolean = true,
) {
    companion object {
        const val SINGLE_PROFILE_ID = 1
    }
}
