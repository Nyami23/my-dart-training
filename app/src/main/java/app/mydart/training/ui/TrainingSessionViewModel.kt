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
import app.mydart.training.logic.game.GameCatalog
import app.mydart.training.logic.game.GameClock
import app.mydart.training.logic.game.GameEntry
import app.mydart.training.logic.game.GameProgress
import app.mydart.training.logic.game.GameRunner
import app.mydart.training.logic.game.GameSettings
import app.mydart.training.logic.game.HitCategory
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
    val progress: GameProgress = GameProgress(0, 0, null),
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
) {
    val draftComplete: Boolean get() = draft.isNotEmpty() && draft.none { it == null }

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
        loadRecord(gameId)
    }

    /** Zurück zur Übungsinfo, um dieselbe Übung noch einmal zu spielen. */
    fun playAgain() {
        val entry = _state.value?.entry ?: return
        val settings = _state.value?.settings ?: entry.defaultSettings
        cancelBooking()
        runner = null
        sessionId = null
        segmentStart = null
        // Der Zufalls-Startwert gehört zur alten Einheit und wird beim Start neu gesetzt.
        _state.value = TrainingSessionUiState(entry = entry, settings = settings.copy(extras = ""))
        loadRecord(entry.id)
    }

    fun setTarget(target: Int) = change { it.copy(settings = it.settings.copy(target = target)) }

    fun setPlannedDarts(darts: Int) = change { it.copy(settings = it.settings.copy(plannedDarts = darts)) }

    /** Legt die Einheit an und wechselt ins Spielen. */
    fun startSession() {
        val current = _state.value ?: return
        val factory = current.entry.factory ?: return
        // Der Startwert des Zufalls gehört zur Regelkopie: Nur so lässt sich eine unterbrochene
        // Einheit mit derselben Zielfolge fortsetzen (docs/TRAINING_GAMES.md, A10 und D5).
        val seed = clock.nowMillis()
        val settings = current.settings.withExtra(SEED_KEY, seed.toString())
        val started = clock.nowMillis()
        runner = factory.start(settings, Random(seed))
        _state.value = current.copy(settings = settings, phase = SessionPhase.Playing)
        segmentStart = started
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
            val seed = session.settings.extra(SEED_KEY)?.toLongOrNull() ?: session.startedAt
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
            loadRecord(session.gameId)
            refresh()
        }
    }

    // --- Eingabe --------------------------------------------------------------------------------

    /** Trägt eine Einordnung ein: in den gewählten Platz, sonst in den nächsten freien. */
    fun pressCategory(category: HitCategory) {
        cancelBooking()
        change { current ->
            if (current.phase != SessionPhase.Playing) return@change current
            val slot = current.selectedSlot ?: current.draft.indexOfFirst { it == null }
            if (slot !in current.draft.indices) return@change current
            val draft = current.draft.toMutableList().also { it[slot] = category }
            current.copy(draft = draft, selectedSlot = null)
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

    /** Bucht sofort, ohne die Korrekturzeit abzuwarten. */
    fun bookNow() {
        cancelBooking()
        book()
    }

    /**
     * Nimmt zurück: erst die laufende, noch nicht gebuchte Aufnahme, danach jeweils die letzte
     * gebuchte Aufnahme samt Stand (docs/ACCEPTANCE_TESTS.md, T14).
     */
    fun undo() {
        cancelBooking()
        val current = _state.value ?: return
        if (current.draft.any { it != null }) {
            change { it.copy(draft = it.draft.map { _ -> null }, selectedSlot = null) }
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
        change { it.copy(phase = SessionPhase.Paused, selectedSlot = null) }
        saveProgress()
    }

    fun continuePlaying() {
        segmentStart = clock.nowMillis()
        change { it.copy(phase = SessionPhase.Playing) }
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
        change { it.copy(phase = SessionPhase.Paused, askExit = true) }
    }

    fun dismissExit() = change { it.copy(askExit = false) }

    /** Beendet die Einheit vorzeitig. Sie bleibt gespeichert, zählt aber nicht als Rekord. */
    fun abortSession() {
        cancelBooking()
        stopTiming()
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

    private fun cancelBooking() {
        bookingJob?.cancel()
        bookingJob = null
        if (_state.value?.bookingPending == true) {
            _state.update { it?.copy(bookingPending = false) }
        }
    }

    private fun book() {
        val current = _state.value ?: return
        val active = runner ?: return
        if (!current.draftComplete) return
        val categories = current.draft.filterNotNull()
        val position = active.visitCount
        val visit = active.apply(VisitInput.Categories(categories))
        change { it.copy(bookedCategories = it.bookedCategories + listOf(categories)) }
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
                draft = List(darts) { null },
                selectedSlot = null,
                progress = active.progress,
                visitNumber = active.visitCount + 1,
                canUndo = active.canUndo,
                bookingPending = false,
            )
        }
    }

    private fun loadRecord(gameId: String) {
        viewModelScope.launch {
            val best = repository.bestResult(gameId)
            _state.update { if (it?.entry?.id == gameId) it.copy(record = best) else it }
        }
    }

    private fun change(transform: (TrainingSessionUiState) -> TrainingSessionUiState) {
        _state.update { it?.let(transform) }
    }

    companion object {
        /** Schlüssel des Zufalls-Startwerts in [GameSettings.extras]. */
        const val SEED_KEY = "seed"

        /** Vorschlag aus docs/UI_UX.md: drei Sekunden ohne blockierenden Dialog. */
        const val BOOKING_DELAY_MILLIS = 3_000L

        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as MyDartApplication
                TrainingSessionViewModel(application.trainingRepository)
            }
        }
    }
}
