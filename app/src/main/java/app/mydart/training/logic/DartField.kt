package app.mydart.training.logic

/**
 * Ein Feld auf der Scheibe, identifiziert nach Segment und Ring (docs/TECHNICAL_SPECIFICATION.md,
 * "Domänenlogik"). Kein Pixel- oder Touch-Bezug: Die App hat keine interaktive Scheibe.
 *
 * Kodierung: [segment] 1–20 mit [multiplier] 1–3, das Bull-Feld als Segment 25 mit Faktor 1 (äußeres
 * Bull, 25 Punkte) oder 2 (Bullseye, 50 Punkte). Ein Fehlwurf ist Segment 0 mit Faktor 0.
 */
data class DartField(val segment: Int, val multiplier: Int) {

    init {
        require(isValid(segment, multiplier)) { "Kein Feld auf der Scheibe: segment=$segment, multiplier=$multiplier" }
    }

    val points: Int get() = segment * multiplier

    /** Das Bullseye zählt als Doppel (docs/REQUIREMENTS.md, Double In/Out). */
    val isDouble: Boolean get() = multiplier == 2

    val isMiss: Boolean get() = segment == 0

    /** Kurzschreibweise wie im Dart üblich: S20, D16, T19, 25, 50, Miss. */
    val label: String
        get() = when {
            isMiss -> "Miss"
            segment == BULL_SEGMENT -> points.toString()
            multiplier == 1 -> "S$segment"
            multiplier == 2 -> "D$segment"
            else -> "T$segment"
        }

    companion object {
        const val BULL_SEGMENT = 25

        val MISS = DartField(0, 0)
        val OUTER_BULL = DartField(BULL_SEGMENT, 1)
        val BULL = DartField(BULL_SEGMENT, 2)

        fun single(segment: Int) = DartField(segment, 1)
        fun double(segment: Int) = DartField(segment, 2)
        fun triple(segment: Int) = DartField(segment, 3)

        /** Alle 63 möglichen Würfe: 60 Felder von 1–20, zwei Bulls und der Fehlwurf. */
        val ALL: List<DartField> = buildList {
            add(MISS)
            for (segment in 1..20) for (multiplier in 1..3) add(DartField(segment, multiplier))
            add(OUTER_BULL)
            add(BULL)
        }

        private fun isValid(segment: Int, multiplier: Int): Boolean = when (segment) {
            0 -> multiplier == 0
            in 1..20 -> multiplier in 1..3
            BULL_SEGMENT -> multiplier in 1..2
            else -> false
        }
    }
}

/**
 * Reihenfolge der Segmente auf der Scheibe. Wird gebraucht, wo Spiele Nachbarfelder auswerten
 * (z. B. benachbarte Segmente bei Fehlwürfen) und die Bedienung links/rechts beschriften muss.
 */
object DartBoard {
    /** Im Uhrzeigersinn ab 20 (docs/TECHNICAL_SPECIFICATION.md). */
    val clockwiseFrom20: List<Int> = listOf(20, 1, 18, 4, 13, 6, 10, 15, 2, 17, 3, 19, 7, 16, 8, 11, 14, 9, 12, 5)

    /** Linker und rechter Nachbar eines Segments, von der Scheibenvorderseite aus gesehen. */
    data class Neighbours(val left: Int, val right: Int)

    fun neighboursOf(segment: Int): Neighbours {
        val index = clockwiseFrom20.indexOf(segment)
        require(index >= 0) { "Kein Segment 1–20: $segment" }
        val size = clockwiseFrom20.size
        return Neighbours(
            left = clockwiseFrom20[(index - 1 + size) % size],
            right = clockwiseFrom20[(index + 1) % size],
        )
    }
}
