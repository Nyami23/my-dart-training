package app.mydart.training.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.mydart.training.logic.DartField
import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.TotalCheck
import app.mydart.training.logic.Visit
import app.mydart.training.logic.X01Rules
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Wie die Aufnahme eingegeben wird (docs/UI_UX.md, "Nach dem Werfen"). */
enum class InputMode { Darts, Total }

/** Ring, der für den nächsten Dart gilt. Nach jedem Dart wieder [Single]. */
enum class Multiplier(val factor: Int) { Single(1), Double(2), Triple(3) }

/**
 * Alles, was der Testbildschirm anzeigt. Der Rest wird aus den gebuchten Aufnahmen abgeleitet,
 * damit Zurücknehmen den Ausgangsstand zwangsläufig wiederherstellt (T14).
 */
data class TestVisitUiState(
    val rule: FinishRule = FinishRule.DoubleOut,
    val startRest: Int = TestVisitViewModel.START_REST,
    /** Gebuchte Aufnahmen, älteste zuerst. */
    val history: List<Visit> = emptyList(),
    /** Darts der laufenden, noch nicht gebuchten Aufnahme. */
    val draft: List<DartField> = emptyList(),
    /** Der Spieler hat die laufende Aufnahme mit der Bust-Taste beendet. */
    val draftBust: Boolean = false,
    /** Zu ersetzender Dart (Index in [draft]) oder null. */
    val selectedSlot: Int? = null,
    val multiplier: Multiplier = Multiplier.Single,
    // Gesamtscore ist die übliche Eingabe am Board: eine Zahl statt drei Feldern.
    // Wer die Felder einzeln erfassen will, schaltet um.
    val mode: InputMode = InputMode.Total,
    val totalText: String = "",
    val error: RejectReason? = null,
    /** Ob die Bust-Taste jetzt etwas bewirken darf. Wird bei jeder Änderung neu berechnet. */
    val bustPossible: Boolean = false,
) {
    /** Rest vor der laufenden Aufnahme. */
    val rest: Int get() = history.lastOrNull()?.restAfter ?: startRest

    /** Die laufende Aufnahme, so wie sie gebucht würde. */
    val draftVisit: Visit
        get() = if (draftBust) X01Rules.bust(rest, draft) else X01Rules.evaluateDarts(rest, draft, rule)

    val draftFinished: Boolean get() = draftBust || X01Rules.isFinished(draftVisit)
}

/**
 * Testbildschirm für die Eingabe einer Aufnahme (Roadmap 0.3.0). Hält alles im Speicher: Gespeichert
 * wird erst, wenn es echte Trainingseinheiten gibt (siehe docs/architecture.md).
 *
 * [bookingDelayMillis]: Zeit nach dem letzten Dart, in der man noch korrigieren kann, bevor die
 * Aufnahme automatisch gebucht wird. Parameter statt Konstante, damit Tests sie verkürzen können.
 */
class TestVisitViewModel(private val bookingDelayMillis: Long = BOOKING_DELAY_MILLIS) : ViewModel() {

    private val _state = MutableStateFlow(TestVisitUiState())
    val state: StateFlow<TestVisitUiState> = _state.asStateFlow()

    private var bookingJob: Job? = null

    // --- Einzeldart-Eingabe -------------------------------------------------------------------

    fun toggleMultiplier(multiplier: Multiplier) = change {
        it.copy(multiplier = if (it.multiplier == multiplier) Multiplier.Single else multiplier, error = null)
    }

    /** Tasten 1–20 mit dem gewählten Ring. */
    fun pressNumber(segment: Int) {
        require(segment in 1..20) { "Segment 1–20 erwartet: $segment" }
        enterDart(DartField(segment, _state.value.multiplier.factor))
    }

    fun pressOuterBull() = enterDart(DartField.OUTER_BULL)

    fun pressBull() = enterDart(DartField.BULL)

    fun pressMiss() = enterDart(DartField.MISS)

    /** Tippt man einen Dart an, wird der nächste eingegebene Dart dessen Ersatz. Nochmal tippen hebt auf. */
    fun selectSlot(index: Int) {
        cancelBooking()
        change { current ->
            if (index !in current.draft.indices) return@change current
            current.copy(selectedSlot = if (current.selectedSlot == index) null else index, error = null)
        }
        scheduleBookingIfFinished()
    }

    /** Bust-Taste: beendet die Aufnahme als Bust, nur wenn ein Bust hier überhaupt möglich ist. */
    fun pressBust() {
        val current = _state.value
        if (current.mode == InputMode.Total) {
            bookTotalBust()
            return
        }
        if (current.draftFinished) return
        if (!current.bustPossible) {
            change { it.copy(error = RejectReason.BustNotPossible) }
            return
        }
        change { it.copy(draftBust = true, selectedSlot = null, multiplier = Multiplier.Single, error = null) }
        scheduleBookingIfFinished()
    }

    // --- Gesamtscore-Eingabe ------------------------------------------------------------------

    fun typeDigit(digit: Int) {
        require(digit in 0..9) { "Ziffer 0–9 erwartet: $digit" }
        change { current ->
            if (current.mode != InputMode.Total) return@change current
            // Führende Nullen würden "05" ergeben: Eine 0 am Anfang wird durch die nächste Ziffer ersetzt.
            val base = if (current.totalText == "0") "" else current.totalText
            if (base.length >= MAX_TOTAL_DIGITS) current else current.copy(totalText = base + digit, error = null)
        }
    }

    fun deleteDigit() = change { it.copy(totalText = it.totalText.dropLast(1), error = null) }

    /** Bestätigt den Gesamtscore. Ungültiges wird mit Grund abgelehnt, die Eingabe bleibt stehen. */
    fun confirmTotal() {
        val current = _state.value
        val total = current.totalText.toIntOrNull() ?: return
        when (val check = X01Rules.checkTotal(current.rest, total, current.rule)) {
            is TotalCheck.Accepted -> change {
                it.copy(history = it.history + check.visit, totalText = "", error = null)
            }
            is TotalCheck.Rejected -> change { it.copy(error = check.reason) }
        }
    }

    private fun bookTotalBust() {
        val current = _state.value
        if (!current.bustPossible) {
            change { it.copy(error = RejectReason.BustNotPossible) }
            return
        }
        change {
            it.copy(history = it.history + X01Rules.bust(it.rest, null), totalText = "", error = null)
        }
    }

    // --- Korrigieren, zurücknehmen, Einstellungen ---------------------------------------------

    /**
     * Nimmt den letzten Schritt zurück: erst die laufende, noch nicht gebuchte Aufnahme, danach jeweils
     * die letzte gebuchte Aufnahme samt Rest und Summen (docs/UI_UX.md, "Nach dem Werfen").
     */
    fun undo() {
        cancelBooking()
        change { current ->
            when {
                current.draft.isNotEmpty() || current.draftBust || current.totalText.isNotEmpty() ->
                    current.copy(draft = emptyList(), draftBust = false, selectedSlot = null, totalText = "", error = null)
                current.history.isNotEmpty() -> current.copy(history = current.history.dropLast(1), error = null)
                else -> current
            }
        }
    }

    fun setMode(mode: InputMode) {
        cancelBooking()
        change {
            // Eine halbe Aufnahme mitzunehmen würde zwei Eingabearten vermischen.
            it.copy(mode = mode, draft = emptyList(), draftBust = false, selectedSlot = null, totalText = "", error = null)
        }
    }

    /** Startet neu. Frühere Aufnahmen wurden nach anderer Regel gewertet und blieben sonst widersprüchlich. */
    fun setRule(rule: FinishRule) {
        cancelBooking()
        _state.value = recompute(TestVisitUiState(rule = rule, mode = _state.value.mode))
    }

    fun restart() = setRule(_state.value.rule)

    /** Bucht sofort, ohne die Korrekturzeit abzuwarten. */
    fun bookNow() {
        cancelBooking()
        bookDraft()
    }

    // --- intern -------------------------------------------------------------------------------

    private fun enterDart(field: DartField) {
        cancelBooking()
        change { current ->
            if (current.mode != InputMode.Darts) return@change current
            val slot = current.selectedSlot
            val newDraft = when {
                slot != null -> current.draft.toMutableList().also { it[slot] = field }
                current.draftFinished -> return@change current
                else -> current.draft + field
            }
            // Beendet ein ersetzter Dart die Aufnahme früher (z. B. Bust), fallen spätere Darts weg.
            val kept = X01Rules.evaluateDarts(current.rest, newDraft, current.rule).darts.orEmpty()
            current.copy(draft = kept, draftBust = false, selectedSlot = null, multiplier = Multiplier.Single, error = null)
        }
        scheduleBookingIfFinished()
    }

    private fun scheduleBookingIfFinished() {
        cancelBooking()
        val current = _state.value
        if (current.mode != InputMode.Darts || current.selectedSlot != null || !current.draftFinished) return
        bookingJob = viewModelScope.launch {
            delay(bookingDelayMillis)
            bookDraft()
        }
    }

    private fun cancelBooking() {
        bookingJob?.cancel()
        bookingJob = null
    }

    private fun bookDraft() = change { current ->
        if (!current.draftFinished) return@change current
        current.copy(
            history = current.history + current.draftVisit,
            draft = emptyList(),
            draftBust = false,
            selectedSlot = null,
            multiplier = Multiplier.Single,
        )
    }

    private fun change(transform: (TestVisitUiState) -> TestVisitUiState) {
        _state.update { recompute(transform(it)) }
    }

    private fun recompute(state: TestVisitUiState): TestVisitUiState {
        val dartsLeft = when (state.mode) {
            InputMode.Darts -> if (state.draftFinished) 0 else ScoreRules.DARTS_PER_VISIT - state.draft.size
            InputMode.Total -> ScoreRules.DARTS_PER_VISIT
        }
        return state.copy(bustPossible = X01Rules.canBust(state.rest, dartsLeft, state.rule))
    }

    companion object {
        const val START_REST = 501

        /** Vorschlag aus docs/UI_UX.md: drei Sekunden ohne blockierenden Dialog. */
        const val BOOKING_DELAY_MILLIS = 3_000L

        private const val MAX_TOTAL_DIGITS = 3
    }
}
