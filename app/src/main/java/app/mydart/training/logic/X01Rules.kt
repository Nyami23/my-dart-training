package app.mydart.training.logic

/** Wie eine Aufnahme endete. */
enum class VisitOutcome {
    /** Weiter im Leg, Rest bleibt über 0. */
    Normal,

    /** Überworfen oder ungültig beendet: Der Rest bleibt wie vor der Aufnahme. */
    Bust,

    /** Rest genau 0 mit gültigem Abschluss. */
    Checkout,
}

/**
 * Eine bestätigte Aufnahme. [darts] ist leer, wenn nur der Gesamtscore bekannt ist
 * (docs/TECHNICAL_SPECIFICATION.md: unbekannte Felder bleiben leer, keine falsche Genauigkeit).
 */
data class Visit(
    val restBefore: Int,
    val restAfter: Int,
    val outcome: VisitOutcome,
    val darts: List<DartField>?,
) {
    /** Zählende Punkte. Beim Bust 0, weil Bustpunkte nie als Score gelten (docs/STATISTICS.md). */
    val score: Int get() = restBefore - restAfter
}

/** Warum ein eingegebener Gesamtscore abgelehnt wird. Die Oberfläche übersetzt das in Klartext. */
enum class RejectReason {
    /** Diese Summe lässt sich mit drei Darts nicht werfen, z. B. 179. */
    NotReachable,

    /** Mehr Punkte als der Rest. Das ist ein Bust und läuft über die eigene Bust-Taste. */
    ExceedsRest,

    /** Bei Double Out bliebe Rest 1, den man nicht beenden kann. Auch das ist ein Bust. */
    LeavesOne,

    /** Der Score würde den Rest auf 0 bringen, aber der Rest ist mit drei Darts nicht auscheckbar. */
    CannotFinish,

    /** Die Bust-Taste passt nicht, weil in der Aufnahme kein Bust mehr möglich ist. */
    BustNotPossible,
}

/** Ergebnis der Prüfung eines Gesamtscores. */
sealed interface TotalCheck {
    data class Accepted(val visit: Visit) : TotalCheck
    data class Rejected(val reason: RejectReason) : TotalCheck
}

/**
 * Auswertung einer Aufnahme im X01-Spiel (Rest herunterzählen, Bust, Checkout).
 * Regeln: docs/REQUIREMENTS.md (X01) und docs/ACCEPTANCE_TESTS.md T04.
 */
object X01Rules {

    /**
     * Wertet Darts der Reihe nach aus und hört beim ersten Bust oder Checkout auf, weitere Darts
     * werden nicht berücksichtigt. Das gibt die Aufnahme mit nur den tatsächlich gezählten Darts zurück.
     *
     * Bust bei: unter 0, bei Double Out Rest 1, bei Double Out Rest 0 ohne Doppel.
     */
    fun evaluateDarts(restBefore: Int, darts: List<DartField>, rule: FinishRule): Visit {
        var rest = restBefore
        val used = mutableListOf<DartField>()
        for (dart in darts.take(ScoreRules.DARTS_PER_VISIT)) {
            used += dart
            rest -= dart.points
            val overshoot = rest < 0
            val leavesOne = rule == FinishRule.DoubleOut && rest == 1
            val finishedWithoutDouble = rest == 0 && rule == FinishRule.DoubleOut && !dart.isDouble
            when {
                overshoot || leavesOne || finishedWithoutDouble -> return bust(restBefore, used)
                rest == 0 -> return Visit(restBefore, 0, VisitOutcome.Checkout, used)
            }
        }
        return Visit(restBefore, rest, VisitOutcome.Normal, used)
    }

    /** Ob die Aufnahme zu Ende ist: Bust, Checkout oder drei Darts geworfen. */
    fun isFinished(visit: Visit): Boolean =
        visit.outcome != VisitOutcome.Normal || (visit.darts?.size ?: 0) >= ScoreRules.DARTS_PER_VISIT

    /**
     * Prüft einen Gesamtscore für eine ganze Aufnahme. Ungültiges wird mit Grund abgelehnt,
     * statt es zu "reparieren" (docs/UI_UX.md: bisherige Eingabe bleibt erhalten).
     *
     * [maxDarts] begrenzt eine Aufnahme auf weniger als die üblichen drei Darts, etwa F4
     * (höchstens zwei Darts je Aufgabe, docs/TRAINING_GAMES.md). Mit drei Darts unlösbare Reste
     * wie 99 oder 105 fallen dadurch automatisch aus dem lösbaren Bereich, ohne eigenen Sonderfall.
     */
    fun checkTotal(restBefore: Int, total: Int, rule: FinishRule, maxDarts: Int = ScoreRules.DARTS_PER_VISIT): TotalCheck {
        if (!ScoreRules.isPossibleTotal(total, maxDarts)) {
            return TotalCheck.Rejected(RejectReason.NotReachable)
        }
        if (total > restBefore) return TotalCheck.Rejected(RejectReason.ExceedsRest)
        val restAfter = restBefore - total
        if (restAfter == 0) {
            return if (ScoreRules.canFinish(restBefore, maxDarts, rule)) {
                TotalCheck.Accepted(Visit(restBefore, 0, VisitOutcome.Checkout, null))
            } else {
                TotalCheck.Rejected(RejectReason.CannotFinish)
            }
        }
        if (rule == FinishRule.DoubleOut && restAfter == 1) return TotalCheck.Rejected(RejectReason.LeavesOne)
        return TotalCheck.Accepted(Visit(restBefore, restAfter, VisitOutcome.Normal, null))
    }

    /**
     * Ob mit den noch freien Darts ein Bust überhaupt möglich ist. Verhindert, dass die Bust-Taste
     * bei Rest 501 und null Darts etwas "überwirft". Probiert alle Folgen durch (höchstens 63³).
     */
    fun canBust(restNow: Int, dartsLeft: Int, rule: FinishRule): Boolean {
        if (dartsLeft <= 0 || restNow <= 0) return false
        return DartField.ALL.any { dart ->
            val after = evaluateDarts(restNow, listOf(dart), rule)
            when (after.outcome) {
                VisitOutcome.Bust -> true
                VisitOutcome.Checkout -> false
                VisitOutcome.Normal -> canBust(after.restAfter, dartsLeft - 1, rule)
            }
        }
    }

    /** Aufnahme, die der Spieler ausdrücklich als Bust meldet. Der Rest bleibt unverändert. */
    fun bust(restBefore: Int, darts: List<DartField>?): Visit =
        Visit(restBefore, restBefore, VisitOutcome.Bust, darts)
}
