package app.mydart.training.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.mydart.training.MyDartApplication
import app.mydart.training.data.SessionStatus
import app.mydart.training.data.TrainingRepository
import app.mydart.training.data.TrainingSession
import app.mydart.training.data.VisitMapping
import app.mydart.training.logic.DartField
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.game.GameCatalog
import app.mydart.training.logic.game.GameClock
import app.mydart.training.logic.game.GameEntry
import app.mydart.training.logic.game.GameExtras
import app.mydart.training.logic.game.GameProgress
import app.mydart.training.logic.game.GameRunner
import app.mydart.training.logic.game.GameSettings
import app.mydart.training.logic.game.HitCategory
import app.mydart.training.logic.game.InputKind
import app.mydart.training.logic.game.VisitInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Abschnitte einer Trainingseinheit (docs/UI_UX.md).
 *
 * Info und Einstellungen liegen zusammen auf einem Bildschirm: Die Erklärung einer Übung ist kurz,
 * und ein eigener Schritt nur für zwei Einstellungen wäre ein Klick ohne Gewinn.
 */
enum class SessionPhase { Info, Playing, Paused, Result }

/**
 * Nach einem Gesamtscore, der die Aufnahme beendet (Checkout) oder als Bust gemeldet wird, fragt
 * die Oberfläche die tatsächliche Dartzahl ab, bevor gebucht wird (docs/TRAINING_GAMES.md, A6).
 */
sealed interface PendingDartCount {
    data class Checkout(val total: Int) : PendingDartCount
    data object Bust : PendingDartCount
}

/** Alles, was der Spielbildschirm anzeigt. */
data class TrainingSessionUiState(
    val entry: GameEntry,
    val phase: SessionPhase = SessionPhase.Info,
    val settings: GameSettings = GameSettings(),
    val targets: List<String> = emptyList(),
    val categoryOptions: List<HitCategory> = emptyList(),
    /** Darts der laufenden Aufnahme. Null an einer Stelle heißt: noch nicht eingegeben. */
    val draft: List<HitCategory?> = emptyList(),
    /** Zu ersetzender Dart (Index in [draft]) oder null. */
    val selectedSlot: Int? = null,
    /** Eingegebene Ziffern bei [InputKind.TotalScore], noch nicht bestätigt. */
    val totalDraft: String = "",
    val totalError: RejectReason? = null,
    /** Gesetzt, solange die Dartzahl zu einem Checkout oder Bust noch fehlt. */
    val pendingDartCount: PendingDartCount? = null,
    /** Felder der laufenden Aufnahme bei [InputKind.FieldPerDart]. Null heißt: noch offen. */
    val fieldDraft: List<DartField?> = emptyList(),
    /** Zu ersetzendes Feld (Index in [fieldDraft]) oder null. */
    val selectedFieldSlot: Int? = null,
    /**
     * Vorgemerkte Zielzahl für den nächsten Ring-Tastendruck, wenn die Übung kein von außen
     * vorgegebenes Ziel kennt (z. B. B7: freie Zahlenwahl statt eines wandernden Ziels).
     */
    val pendingFieldSegment: Int? = null,
    /** Gewählte Trefferzahl bei [InputKind.HitCount], noch nicht gebucht. Null heißt: noch keine Auswahl. */
    val hitCountDraft: Int? = null,
    /** Höchste wählbare Trefferzahl bei [InputKind.HitCount], sonst ohne Bedeutung. */
    val maxHitCount: Int = 0,
    /**
     * Darts, die eine Aufnahme bei [InputKind.TotalScore] höchstens umfasst. Meist drei, aber
     * z. B. bei F4 nur zwei (docs/TRAINING_GAMES.md) – begrenzt die Dartzahl-Abfrage nach Checkout
     * oder Bust.
     */
    val maxTotalDarts: Int = ScoreRules.DARTS_PER_VISIT,
    val progress: GameProgress = GameProgress(0, 0, null),
    /** Maßeinheit des Ergebnisses, etwa "points" oder "darts" (siehe [InputKind]-Regelmodule). */
    val resultUnit: String? = null,
    /** Ob ein niedrigerer Endwert besser ist, etwa Dartzahl bei A6. */
    val lowerIsBetter: Boolean = false,
    val supportsBust: Boolean = false,
    /** Nummer der laufenden Aufnahme, ab 1 für die Anzeige. */
    val visitNumber: Int = 1,
    val canUndo: Boolean = false,
    /** Bester bisher erreichter Wert dieser Übung, null wenn noch keiner gespielt wurde. */
    val record: Int? = null,
    val resultValue: Int? = null,
    val playedMillis: Long = 0,
    /** Die Sicherheitsabfrage beim Zurückgehen ist offen (docs/UI_UX.md). */
    val askExit: Boolean = false,
    /** Die Aufnahme ist vollständig und wird gleich gebucht; bis dahin ist Korrigieren möglich. */
    val bookingPending: Boolean = false,
    /** Diese Einheit wurde nach einer Unterbrechung fortgesetzt (T16). */
    val resumed: Boolean = false,
    /** Die gebuchten Aufnahmen als Einordnungen, für die Fehlerverteilung im Ergebnis. */
    val bookedCategories: List<List<HitCategory>> = emptyList(),
    /** Restzeit bei zeitbegrenzten Übungen wie B10, null ohne Zeitlimit (docs/TRAINING_GAMES.md, B10). */
    val remainingSeconds: Int? = null,
) {
    val inputKind: InputKind? get() = entry.factory?.inputKind
    val draftComplete: Boolean get() = draft.isNotEmpty() && draft.none { it == null }
    val fieldDraftComplete: Boolean get() = fieldDraft.isNotEmpty() && fieldDraft.none { it == null }

    /** Ob gerade etwas eingegeben ist, das "Zurücknehmen" zuerst verwerfen würde. */
    val hasOpenDraft: Boolean
        get() = draft.any { it != null } || fieldDraft.any { it != null } ||
            totalDraft.isNotEmpty() || pendingDartCount != null || hitCountDraft != null

    /** Wie oft jede Einordnung vorkam, über die ganze Einheit. */
    fun categoryCounts(): Map<HitCategory, Int> =
        bookedCategories.flatten().groupingBy { it }.eachCount()
}

/**
 * Führt eine Trainingseinheit von der Übungsinfo bis zum Ergebnis.
 *
 * Gespielt wird über ein Regelmodul ([GameRunner]); dieses ViewModel kennt keine Spielregel,
 * sondern nur den Ablauf, die Eingabe und das Speichern. So teilen sich alle 36 Übungen der
 * Version 0.4.0 denselben Bildschirm.
 *
 * [bookingDelayMillis]: Zeit nach dem letzten Dart, in der man noch korrigieren kann.
 */
class TrainingSessionViewModel(
    private val repository: TrainingRepository,
    private val clock: GameClock = GameClock.System,
    private val bookingDelayMillis: Long = BOOKING_DELAY_MILLIS,
) : ViewModel() {

    private val _state = MutableStateFlow<TrainingSessionUiState?>(null)

    /** Null, solange keine Übung geöffnet ist. */
    val state: StateFlow<TrainingSessionUiState?> = _state.asStateFlow()

    private var runner: GameRunner<*>? = null
    private var sessionId: Long? = null
    private var bookingJob: Job? = null
    private var timeLimitJob: Job? = null

    /** Beginn des laufenden Zeitabschnitts. Pausen zählen nicht zur Spielzeit. */
    private var segmentStart: Long? = null

    // --- Öffnen, starten, fortsetzen ------------------------------------------------------------

    /** Öffnet die Übungsinfo. Mehrfaches Aufrufen für dieselbe Übung ändert nichts. */
    fun open(gameId: String) {
        if (_state.value?.entry?.id == gameId) return
        val entry = GameCatalog.find(gameId) ?: return
        cancelBooking()
        runner = null
        sessionId = null
        segmentStart = null
        _state.value = TrainingSessionUiState(entry = entry, settings = entry.defaultSettings)
        loadRecord(entry)
    }

    /** Zurück zur Übungsinfo, um dieselbe Übung noch einmal zu spielen. */
    fun playAgain() {
        val entry = _state.value?.entry ?: return
        val settings = _state.value?.settings ?: entry.defaultSettings
        cancelBooking()
        runner = null
        sessionId = null
        segmentStart = null
        // Der Zufalls-Startwert gehört zur alten Einheit und wird beim Start neu gesetzt. Andere
        // Einstellungen in extras, etwa der Zielwechsel-Modus bei B1/C2/D1, bleiben erhalten.
        _state.value = TrainingSessionUiState(entry = entry, settings = settings.withoutExtra(GameExtras.SEED_KEY))
        loadRecord(entry)
    }

    fun setTarget(target: Int) = change { it.copy(settings = it.settings.copy(target = target)) }

    fun setPlannedDarts(darts: Int) = change { it.copy(settings = it.settings.copy(plannedDarts = darts)) }

    /** Modus für B1, C2 und D1: Ziel je Aufnahme fest oder sofort nach Treffer weiterschalten. */
    fun setAdvanceMode(mode: String) =
        change { it.copy(settings = it.settings.withExtra(GameExtras.ADVANCE_MODE_KEY, mode)) }

    /** Legt die Einheit an und wechselt ins Spielen. */
    fun startSession() {
        val current = _state.value ?: return
        val factory = current.entry.factory ?: return
        // Der Startwert des Zufalls gehört zur Regelkopie: Nur so lässt sich eine unterbrochene
        // Einheit mit derselben Zielfolge fortsetzen (docs/TRAINING_GAMES.md, A10 und D5).
        val seed = clock.nowMillis()
        val settings = current.settings.withExtra(GameExtras.SEED_KEY, seed.toString())
        val started = clock.nowMillis()
        runner = factory.start(settings, Random(seed))
        _state.value = current.copy(settings = settings, phase = SessionPhase.Playing)
        segmentStart = started
        watchTimeLimit()
        viewModelScope.launch {
            sessionId = repository.startSession(
                TrainingSession(
                    gameId = current.entry.id,
                    status = SessionStatus.Running,
                    startedAt = started,
                    settings = settings,
                    resultUnit = runner?.resultUnit,
                ),
            )
        }
        refresh()
    }

    /**
     * Setzt eine unterbrochene Einheit fort. Die gespeicherten Aufnahmen werden erneut
     * ausgewertet, damit kein Zwischenstand neben den Aufnahmen existiert (T16).
     */
    fun resumeSession(id: Long) {
        viewModelScope.launch {
            val session = repository.session(id) ?: return@launch
            val entry = GameCatalog.find(session.gameId) ?: return@launch
            val factory = entry.factory ?: return@launch
            val inputs = repository.recordedInputs(id)
            val seed = session.settings.extra(GameExtras.SEED_KEY)?.toLongOrNull() ?: session.startedAt
            cancelBooking()
            runner = factory.resume(session.settings, Random(seed), inputs)
            sessionId = id
            segmentStart = clock.nowMillis()
            _state.value = TrainingSessionUiState(
                entry = entry,
                phase = SessionPhase.Playing,
                settings = session.settings,
                playedMillis = session.playedMillis,
                resumed = true,
                bookedCategories = inputs.filterIsInstance<VisitInput.Categories>().map { it.values },
            )
            watchTimeLimit()
            loadRecord(entry)
            refresh()
        }
    }

    // --- Eingabe --------------------------------------------------------------------------------

    /**
     * Trägt eine Einordnung ein: in den gewählten Platz, sonst in den nächsten freien.
     *
     * Das Ziel wird direkt danach neu abgefragt: Bei den meisten Übungen bleibt es für die ganze
     * Aufnahme gleich, aber B1/C2/D1 im Modus "Fortlaufend" können es schon nach diesem Dart
     * weiterschalten (docs/architecture.md).
     */
    fun pressCategory(category: HitCategory) {
        cancelBooking()
        val active = runner
        change { current ->
            if (current.phase != SessionPhase.Playing) return@change current
            val slot = current.selectedSlot ?: current.draft.indexOfFirst { it == null }
            if (slot !in current.draft.indices) return@change current
            val draft = current.draft.toMutableList().also { it[slot] = category }
            val targets = active?.liveTargets(draft) ?: current.targets
            current.copy(draft = draft, selectedSlot = null, targets = targets)
        }
        scheduleBookingIfComplete()
    }

    /** Tippt man einen Dart an, wird die nächste Eingabe dessen Ersatz. Nochmal tippen hebt auf. */
    fun selectSlot(index: Int) {
        cancelBooking()
        change { current ->
            if (index !in current.draft.indices) return@change current
            current.copy(selectedSlot = if (current.selectedSlot == index) null else index)
        }
        scheduleBookingIfComplete()
    }

    // --- Gesamtscore-Eingabe (A5, A6, A11, A12) --------------------------------------------------

    fun typeDigit(digit: Int) {
        require(digit in 0..9) { "Ziffer 0–9 erwartet: $digit" }
        cancelBooking()
        change { current ->
            if (current.pendingDartCount != null) return@change current
            // Führende Nullen würden "05" ergeben: Eine 0 am Anfang wird durch die nächste Ziffer ersetzt.
            val base = if (current.totalDraft == "0") "" else current.totalDraft
            if (base.length >= MAX_TOTAL_DIGITS) current else current.copy(totalDraft = base + digit, totalError = null)
        }
    }

    fun deleteDigit() = change { it.copy(totalDraft = it.totalDraft.dropLast(1), totalError = null) }

    /**
     * Bestätigt den Gesamtscore. Beendet er die Aufnahme mit Checkout, fragt die Oberfläche erst
     * die tatsächliche Dartzahl ab, bevor gebucht wird (docs/TRAINING_GAMES.md, A6).
     */
    fun confirmTotal() {
        cancelBooking()
        val active = runner ?: return
        val total = _state.value?.totalDraft?.toIntOrNull()
        if (total == null) {
            change { it.copy(totalError = RejectReason.NotReachable) }
            return
        }
        val reason = active.validateTotal(total)
        if (reason != null) {
            change { it.copy(totalError = reason) }
            return
        }
        if (active.totalFinishesWithCheckout(total)) {
            change { it.copy(pendingDartCount = PendingDartCount.Checkout(total), totalError = null) }
        } else {
            bookTotal(total, active.dartsInNextVisit)
        }
    }

    /** Bust-Taste: meldet die laufende Aufnahme ausdrücklich als überworfen. */
    fun pressBust() {
        cancelBooking()
        val active = runner ?: return
        if (!active.supportsBust) return
        change { it.copy(pendingDartCount = PendingDartCount.Bust, totalError = null) }
    }

    /** Wählt die tatsächliche Dartzahl für den vorgemerkten Checkout oder Bust und bucht. */
    fun pickDartCount(darts: Int) {
        when (val pending = _state.value?.pendingDartCount ?: return) {
            is PendingDartCount.Checkout -> bookTotal(pending.total, darts)
            PendingDartCount.Bust -> bookBust(darts)
        }
    }

    fun dismissDartCount() = change { it.copy(pendingDartCount = null) }

    // --- Feld-pro-Dart-Eingabe (A10) --------------------------------------------------------------

    /** Tippt man ein Feld an, wird die nächste Eingabe dessen Ersatz. Nochmal tippen hebt auf. */
    fun selectFieldSlot(index: Int) {
        cancelBooking()
        change { current ->
            if (index !in current.fieldDraft.indices) return@change current
            current.copy(selectedFieldSlot = if (current.selectedFieldSlot == index) null else index)
        }
        scheduleFieldBookingIfComplete()
    }

    /** Merkt die Zielzahl für den nächsten Ring-Tastendruck vor (B7: freie Zahlenwahl). */
    fun selectFieldNumber(segment: Int) {
        change { it.copy(pendingFieldSegment = segment) }
    }

    /** Trägt den Ring (oder Fehlwurf) für das aktuell vorgegebene oder vorgemerkte Ziel ein. */
    fun pressRing(multiplier: Int) {
        cancelBooking()
        change { current ->
            if (current.phase != SessionPhase.Playing) return@change current
            val slot = current.selectedFieldSlot ?: current.fieldDraft.indexOfFirst { it == null }
            if (slot !in current.fieldDraft.indices) return@change current
            // "Bull" ist keine Zahl: das Ziellabel von E6 für diesen Wurf (docs/TRAINING_GAMES.md, E6).
            val targetLabel = current.targets.getOrNull(slot)
            val targetSegment = targetLabel?.toIntOrNull()
                ?: if (targetLabel == BULL_TARGET_LABEL) DartField.BULL_SEGMENT else current.pendingFieldSegment
            val field = if (multiplier == 0 || targetSegment == null) {
                DartField.MISS
            } else {
                DartField(targetSegment, multiplier)
            }
            val fieldDraft = current.fieldDraft.toMutableList().also { it[slot] = field }
            current.copy(fieldDraft = fieldDraft, selectedFieldSlot = null, pendingFieldSegment = null)
        }
        scheduleFieldBookingIfComplete()
    }

    // --- Trefferzahl-Eingabe (C1, C5, C7, C10, E5) -------------------------------------------------

    /** Wählt die Trefferzahl dieser Aufnahme (0 bis [TrainingSessionUiState.maxHitCount]). */
    fun pressHitCount(count: Int) {
        cancelBooking()
        change { current ->
            if (current.phase != SessionPhase.Playing) return@change current
            if (count !in 0..current.maxHitCount) return@change current
            current.copy(hitCountDraft = count)
        }
        scheduleHitCountBookingIfComplete()
    }

    /** Bucht sofort, ohne die Korrekturzeit abzuwarten. */
    fun bookNow() {
        cancelBooking()
        when (_state.value?.inputKind) {
            InputKind.FieldPerDart -> bookFields()
            InputKind.HitCount -> bookHits()
            else -> book()
        }
    }

    /**
     * Nimmt zurück: erst die laufende, noch nicht gebuchte Aufnahme, danach jeweils die letzte
     * gebuchte Aufnahme samt Stand (docs/ACCEPTANCE_TESTS.md, T14).
     */
    fun undo() {
        cancelBooking()
        val current = _state.value ?: return
        if (current.draft.any { it != null }) {
            // Zurueck auf das Ziel vor dieser Aufnahme: Bei B1/C2/D1 im Modus "Fortlaufend" kann
            // ein schon getippter Dart das angezeigte Ziel weitergeschaltet haben.
            val targets = runner?.targets ?: current.targets
            change { it.copy(draft = it.draft.map { _ -> null }, selectedSlot = null, targets = targets) }
            return
        }
        if (current.fieldDraft.any { it != null }) {
            change {
                it.copy(fieldDraft = it.fieldDraft.map { _ -> null }, selectedFieldSlot = null, pendingFieldSegment = null)
            }
            return
        }
        if (current.pendingDartCount != null || current.totalDraft.isNotEmpty()) {
            change { it.copy(pendingDartCount = null, totalDraft = "", totalError = null) }
            return
        }
        if (current.hitCountDraft != null) {
            change { it.copy(hitCountDraft = null) }
            return
        }
        val active = runner ?: return
        val position = active.visitCount - 1
        if (!active.undo()) return
        change { it.copy(bookedCategories = it.bookedCategories.dropLast(1)) }
        val id = sessionId
        if (id != null) {
            viewModelScope.launch { repository.removeVisitsFrom(id, position) }
        }
        refresh()
    }

    // --- Pause, Abbruch, Ende -------------------------------------------------------------------

    fun pause() {
        cancelBooking()
        stopTiming()
        cancelTimeLimitWatcher()
        change { it.copy(phase = SessionPhase.Paused, selectedSlot = null) }
        saveProgress()
    }

    fun continuePlaying() {
        segmentStart = clock.nowMillis()
        change { it.copy(phase = SessionPhase.Playing) }
        watchTimeLimit()
    }

    /** Fragt beim Zurückgehen nach, damit eine laufende Einheit nicht versehentlich endet. */
    fun requestExit() {
        val current = _state.value ?: return
        if (current.phase == SessionPhase.Info || current.phase == SessionPhase.Result) {
            close()
            return
        }
        cancelBooking()
        stopTiming()
        cancelTimeLimitWatcher()
        change { it.copy(phase = SessionPhase.Paused, askExit = true) }
    }

    fun dismissExit() = change { it.copy(askExit = false) }

    /** Beendet die Einheit vorzeitig. Sie bleibt gespeichert, zählt aber nicht als Rekord. */
    fun abortSession() {
        cancelBooking()
        stopTiming()
        cancelTimeLimitWatcher()
        val id = sessionId
        val played = _state.value?.playedMillis ?: 0
        if (id != null) {
            viewModelScope.launch {
                repository.session(id)?.let { session ->
                    repository.updateSession(
                        session.copy(
                            status = SessionStatus.Aborted,
                            finishedAt = clock.nowMillis(),
                            playedMillis = played,
                            dartsThrown = runner?.progress?.dartsThrown ?: 0,
                        ),
                    )
                }
            }
        }
        close()
    }

    /** Schließt den Bildschirm, ohne an der Einheit etwas zu ändern. */
    fun close() {
        cancelBooking()
        stopTiming()
        cancelTimeLimitWatcher()
        runner = null
        sessionId = null
        _state.value = null
    }

    // --- intern ---------------------------------------------------------------------------------

    private fun scheduleBookingIfComplete() {
        cancelBooking()
        val current = _state.value ?: return
        if (current.selectedSlot != null || !current.draftComplete) return
        change { it.copy(bookingPending = true) }
        bookingJob = viewModelScope.launch {
            delay(bookingDelayMillis)
            book()
        }
    }

    private fun scheduleFieldBookingIfComplete() {
        cancelBooking()
        val current = _state.value ?: return
        if (current.selectedFieldSlot != null || !current.fieldDraftComplete) return
        change { it.copy(bookingPending = true) }
        bookingJob = viewModelScope.launch {
            delay(bookingDelayMillis)
            bookFields()
        }
    }

    private fun scheduleHitCountBookingIfComplete() {
        cancelBooking()
        val current = _state.value ?: return
        if (current.hitCountDraft == null) return
        change { it.copy(bookingPending = true) }
        bookingJob = viewModelScope.launch {
            delay(bookingDelayMillis)
            bookHits()
        }
    }

    private fun cancelBooking() {
        bookingJob?.cancel()
        bookingJob = null
        if (_state.value?.bookingPending == true) {
            _state.update { it?.copy(bookingPending = false) }
        }
    }

    /**
     * Überwacht ein Zeitlimit (B10) außerhalb des Regelmoduls: Das Regelmodul kennt nur Darts und
     * Aufnahmen, nicht die echte Uhrzeit (docs/architecture.md). Ohne Zeitlimit tut diese Funktion
     * nichts.
     */
    private fun watchTimeLimit() {
        timeLimitJob?.cancel()
        val limitSeconds = _state.value?.settings?.timeLimitSeconds ?: return
        val limitMillis = limitSeconds * 1_000L
        timeLimitJob = viewModelScope.launch {
            while (true) {
                val start = segmentStart ?: break
                val playedNow = (_state.value?.playedMillis ?: 0) + (clock.nowMillis() - start)
                val remaining = ((limitMillis - playedNow) / 1_000L).coerceAtLeast(0)
                change { it.copy(remainingSeconds = remaining.toInt()) }
                if (playedNow >= limitMillis) {
                    finish()
                    break
                }
                delay(1_000)
            }
        }
    }

    private fun cancelTimeLimitWatcher() {
        timeLimitJob?.cancel()
        timeLimitJob = null
    }

    private fun book() {
        val current = _state.value ?: return
        val active = runner ?: return
        if (!current.draftComplete) return
        val categories = current.draft.filterNotNull()
        persistVisit(active, VisitInput.Categories(categories))
        change { it.copy(bookedCategories = it.bookedCategories + listOf(categories)) }
    }

    private fun bookTotal(total: Int, darts: Int) {
        val active = runner ?: return
        persistVisit(active, VisitInput.Total(total, darts))
    }

    private fun bookBust(darts: Int) {
        val active = runner ?: return
        persistVisit(active, VisitInput.Bust(darts))
    }

    private fun bookFields() {
        val current = _state.value ?: return
        val active = runner ?: return
        if (!current.fieldDraftComplete) return
        persistVisit(active, VisitInput.Fields(current.fieldDraft))
    }

    private fun bookHits() {
        val current = _state.value ?: return
        val active = runner ?: return
        val count = current.hitCountDraft ?: return
        persistVisit(active, VisitInput.Hits(count, active.dartsInNextVisit))
    }

    /** Wertet eine Eingabe aus, speichert die Aufnahme und aktualisiert die Oberfläche. */
    private fun persistVisit(active: GameRunner<*>, input: VisitInput) {
        val position = active.visitCount
        val visit = active.apply(input)
        val id = sessionId
        if (id != null) {
            viewModelScope.launch {
                repository.addVisit(
                    VisitMapping.toRow(visit, id, position, active.inputKind),
                    VisitMapping.toDartRows(visit),
                )
            }
        }
        refresh()
        if (active.isFinished) finish()
    }

    private fun finish() {
        stopTiming()
        cancelTimeLimitWatcher()
        val active = runner ?: return
        val id = sessionId
        val played = _state.value?.playedMillis ?: 0
        val result = active.resultValue
        change { it.copy(phase = SessionPhase.Result, resultValue = result) }
        if (id != null) {
            viewModelScope.launch {
                repository.session(id)?.let { session ->
                    repository.updateSession(
                        session.copy(
                            status = SessionStatus.Finished,
                            finishedAt = clock.nowMillis(),
                            playedMillis = played,
                            resultValue = result,
                            resultUnit = active.resultUnit,
                            dartsThrown = active.progress.dartsThrown,
                        ),
                    )
                }
            }
        }
    }

    /** Hält Spielzeit und Dartzahl in der Datenbank aktuell, damit ein Prozessende wenig kostet. */
    private fun saveProgress() {
        val id = sessionId ?: return
        val played = _state.value?.playedMillis ?: return
        val darts = runner?.progress?.dartsThrown ?: 0
        viewModelScope.launch {
            repository.session(id)?.let { session ->
                repository.updateSession(session.copy(playedMillis = played, dartsThrown = darts))
            }
        }
    }

    private fun stopTiming() {
        val start = segmentStart ?: return
        segmentStart = null
        val elapsed = clock.nowMillis() - start
        _state.update { it?.copy(playedMillis = it.playedMillis + elapsed) }
    }

    /** Übernimmt den Stand des Regelmoduls in die Oberfläche. */
    private fun refresh() {
        val active = runner ?: return
        _state.update { current ->
            current ?: return@update null
            val darts = active.dartsInNextVisit
            current.copy(
                targets = active.targets,
                categoryOptions = active.categoryOptions,
                draft = if (active.inputKind == InputKind.CategoryPerDart) List(darts) { null } else emptyList(),
                selectedSlot = null,
                totalDraft = "",
                totalError = null,
                pendingDartCount = null,
                fieldDraft = if (active.inputKind == InputKind.FieldPerDart) List(darts) { null } else emptyList(),
                selectedFieldSlot = null,
                pendingFieldSegment = null,
                hitCountDraft = null,
                maxHitCount = darts,
                maxTotalDarts = darts,
                progress = active.progress,
                resultUnit = active.resultUnit,
                lowerIsBetter = active.lowerIsBetter,
                supportsBust = active.supportsBust,
                visitNumber = active.visitCount + 1,
                canUndo = active.canUndo,
                bookingPending = false,
            )
        }
    }

    private fun loadRecord(entry: GameEntry) {
        viewModelScope.launch {
            val best = repository.bestResult(entry.id, entry.lowerIsBetter)
            _state.update { if (it?.entry?.id == entry.id) it.copy(record = best) else it }
        }
    }

    private fun change(transform: (TrainingSessionUiState) -> TrainingSessionUiState) {
        _state.update { it?.let(transform) }
    }

    companion object {
        /** Vorschlag aus docs/UI_UX.md: drei Sekunden ohne blockierenden Dialog. */
        const val BOOKING_DELAY_MILLIS = 3_000L

        /** 180 ist der höchste Gesamtscore einer Aufnahme, drei Ziffern reichen damit immer. */
        private const val MAX_TOTAL_DIGITS = 3

        /** Ziellabel für Bull-Darts bei wechselnden Zielen (E6, siehe BullSwitchTarget.Bull.label). */
        const val BULL_TARGET_LABEL = "Bull"

        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as MyDartApplication
                TrainingSessionViewModel(application.trainingRepository)
            }
        }
    }
}
