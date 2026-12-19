package app.mydart.training.logic

/** Wie ein Leg beendet werden muss (docs/REQUIREMENTS.md, X01). */
enum class FinishRule {
    /** Der letzte Dart muss ein Doppel oder das Bullseye sein. Standard in Matches. */
    DoubleOut,

    /** Jeder Dart darf beenden. Nur in einzelnen Übungen, z. B. A6 (docs/TRAINING_GAMES.md). */
    SingleOut,
}

/**
 * Prüft Punktzahlen gegen die Felder, die man tatsächlich treffen kann.
 *
 * Bewusst keine Intervallprüfung (docs/TECHNICAL_SPECIFICATION.md): Mit drei Darts sind 0–180
 * nicht lückenlos erreichbar, z. B. nie 179, und viele Rest-Werte lassen sich nicht auschecken.
 */
object ScoreRules {

    const val DARTS_PER_VISIT = 3

    private val doublePoints: Set<Int> = DartField.ALL.filter { it.isDouble }.map { it.points }.toSet()

    /**
     * Summen, die mit genau n Darts möglich sind (Index = n). Fehlwürfe zählen mit,
     * deshalb ist jede Summe für n Darts auch für n + 1 Darts möglich.
     */
    private val totalsByDartCount: List<Set<Int>> = buildList {
        add(setOf(0))
        repeat(DARTS_PER_VISIT) {
            val previous = last()
            add(previous.flatMap { sum -> DartField.ALL.map { sum + it.points } }.toSet())
        }
    }

    /** Ob die Summe mit höchstens [darts] Darts (1–3) geworfen werden kann. Docs: ACCEPTANCE_TESTS T03. */
    fun isPossibleTotal(total: Int, darts: Int): Boolean {
        require(darts in 1..DARTS_PER_VISIT) { "darts muss 1–3 sein: $darts" }
        return total in totalsByDartCount[darts]
    }

    /**
     * Ob [rest] mit höchstens [darts] Darts ausgecheckt werden kann. Docs: ACCEPTANCE_TESTS T01 bis T04.
     * Beispiel Double Out: 170 geht mit T20, T20, Bullseye. 169 geht nie.
     */
    fun canFinish(rest: Int, darts: Int, rule: FinishRule): Boolean {
        require(darts in 1..DARTS_PER_VISIT) { "darts muss 1–3 sein: $darts" }
        if (rest < 1) return false
        return when (rule) {
            // Jede Summe >= 1 braucht mindestens einen echten Treffer, der dann beenden darf.
            FinishRule.SingleOut -> isPossibleTotal(rest, darts)
            // Letzter Dart ist ein Doppel, davor beliebige Darts (auch keiner).
            FinishRule.DoubleOut -> doublePoints.any { double ->
                (0 until darts).any { before -> (rest - double) in totalsByDartCount[before] }
            }
        }
    }
}
