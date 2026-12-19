package app.mydart.training.logic

/** Ergebnis der Prüfung eines Spitznamens. */
enum class NicknameCheck { Ok, Empty, TooLong }

/**
 * Regeln für den Spitznamen im Profil.
 *
 * Das Limit ist bewusst großzügig: Alle Daten liegen lokal, es gibt keinen Speicher- oder
 * Anzeigegrund für knappe Namen. Es verhindert nur absurde Eingaben (z. B. versehentlich eingefügte Texte).
 */
object NicknameRules {
    const val MAX_LENGTH = 100

    /** Entfernt Leerzeichen am Rand, damit "  Julia " und "Julia" derselbe Name sind. */
    fun clean(raw: String): String = raw.trim()

    fun check(raw: String): NicknameCheck {
        val name = clean(raw)
        return when {
            name.isEmpty() -> NicknameCheck.Empty
            // Zeichen statt UTF-16-Einheiten zählen: Ein Emoji ist für Menschen ein Zeichen, nicht zwei.
            name.codePointCount(0, name.length) > MAX_LENGTH -> NicknameCheck.TooLong
            else -> NicknameCheck.Ok
        }
    }
}
