package app.mydart.training.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import app.mydart.training.R
import app.mydart.training.logic.DartBoard
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.game.GameExtras
import app.mydart.training.logic.game.HitCategory
import app.mydart.training.logic.game.InputKind
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.ChoiceChip
import app.mydart.training.ui.SessionPhase
import app.mydart.training.ui.TrainingSessionUiState
import app.mydart.training.ui.TrainingSessionViewModel
import app.mydart.training.ui.theme.Accent
import app.mydart.training.ui.theme.Background
import app.mydart.training.ui.theme.InputSurface
import app.mydart.training.ui.theme.Negative
import app.mydart.training.ui.theme.TextPrimary
import app.mydart.training.ui.theme.TextSecondary

/** Höhe der Hinweiszeile, damit die Tasten beim Wechsel des Hinweises nicht springen. */
private val HintHeight = 24.dp

/** Die drei Around-the-Clock-Varianten, die den Zielwechsel-Modus anbieten (docs/TRAINING_GAMES.md). */
private val AROUND_THE_CLOCK_IDS = setOf("B1", "C2", "D1")

/**
 * Eine Trainingseinheit von der Übungsinfo bis zum Ergebnis.
 *
 * Derselbe Bildschirm bedient alle Übungen: Was gespielt wird, bestimmt das Regelmodul im
 * ViewModel (docs/architecture.md, "Trainingseinheiten").
 */
@Composable
fun GameSessionScreen(
    state: TrainingSessionUiState,
    viewModel: TrainingSessionViewModel,
    onClose: () -> Unit,
) {
    // Beim Spielen bleibt der Bildschirm an: Zwischen zwei Aufnahmen vergeht am Board mehr Zeit
    // als die übliche Abschaltzeit (docs/UI_UX.md).
    val view = LocalView.current
    DisposableEffect(state.phase) {
        view.keepScreenOn = state.phase == SessionPhase.Playing
        onDispose { view.keepScreenOn = false }
    }

    BackHandler { viewModel.requestExit() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = state.entry.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = viewModel::requestExit) { Text(stringResource(R.string.test_back)) }
        }

        when (state.phase) {
            SessionPhase.Info -> InfoSection(state, viewModel)
            SessionPhase.Playing, SessionPhase.Paused -> PlaySection(state, viewModel)
            SessionPhase.Result -> ResultSection(state, viewModel, onClose)
        }
    }

    if (state.askExit) {
        AlertDialog(
            onDismissRequest = viewModel::dismissExit,
            title = { Text(stringResource(R.string.game_exit_title)) },
            text = { Text(stringResource(R.string.game_exit_text)) },
            confirmButton = {
                TextButton(onClick = viewModel::abortSession) { Text(stringResource(R.string.game_exit_confirm)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissExit()
                        viewModel.continuePlaying()
                    },
                ) { Text(stringResource(R.string.game_exit_cancel)) }
            },
        )
    }
}

@Composable
private fun InfoSection(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    infoRes(state.entry.id)?.let { info ->
        AppCard {
            // Groesser als sonstiger Fliesstext: Das ist der erste Text, den man vor einer neuen
            // Uebung liest, und soll ohne Heranzoomen gut lesbar sein.
            Text(stringResource(info), style = MaterialTheme.typography.bodyLarge)
        }
    }
    AppCard {
        // Die 1-bis-20-Auswahl ist nur für Übungen mit einer einzelnen Zielzahl gedacht (A2 bis A4).
        // A12 etwa hat auch ein "target", aber als Punkteziel (50/60/80/100), keine Scheibenzahl.
        if (state.settings.target != null && state.inputKind == InputKind.CategoryPerDart) {
            Text(stringResource(R.string.game_target), style = MaterialTheme.typography.titleMedium)
            // Alle Zahlen wählbar: A2 erlaubt Ziele 1–20 (docs/TRAINING_GAMES.md).
            NumberChips(selected = state.settings.target, onSelect = viewModel::setTarget)
        }
        state.settings.plannedDarts?.let {
            Text(
                text = "${stringResource(R.string.game_darts)}: $it",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
        // Nur bei B1, C2 und D1: Ziel je Aufnahme fest, oder sofort nach Treffer weiterschalten.
        if (state.entry.id in AROUND_THE_CLOCK_IDS) {
            Text(stringResource(R.string.game_advance_mode_title), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(
                    selected = state.settings.extra(GameExtras.ADVANCE_MODE_KEY) != GameExtras.ADVANCE_PER_HIT,
                    label = stringResource(R.string.game_advance_mode_per_visit),
                    onClick = { viewModel.setAdvanceMode(GameExtras.ADVANCE_PER_VISIT) },
                )
                ChoiceChip(
                    selected = state.settings.extra(GameExtras.ADVANCE_MODE_KEY) == GameExtras.ADVANCE_PER_HIT,
                    label = stringResource(R.string.game_advance_mode_per_hit),
                    onClick = { viewModel.setAdvanceMode(GameExtras.ADVANCE_PER_HIT) },
                )
            }
        }
        state.record?.let {
            Text(
                text = stringResource(R.string.training_record_short, it),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
    Button(onClick = viewModel::startSession, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.game_start))
    }
}

@Composable
private fun NumberChips(selected: Int?, onSelect: (Int) -> Unit) {
    // Vier Reihen zu fünf Zahlen: feste Anordnung, damit eine Zahl immer an derselben Stelle liegt.
    (1..20).chunked(5).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            row.forEach { number ->
                Box(modifier = Modifier.weight(1f)) {
                    ChoiceChip(
                        selected = number == selected,
                        label = number.toString(),
                        onClick = { onSelect(number) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaySection(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    val target = state.targets.firstOrNull()?.toIntOrNull()
    val paused = state.phase == SessionPhase.Paused
    val inputKind = state.inputKind

    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        R.string.game_progress,
                        state.progress.dartsThrown,
                        state.progress.plannedDarts ?: state.progress.dartsThrown,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                Text(
                    text = if (inputKind == InputKind.CategoryPerDart ||
                        (inputKind == InputKind.HitCount && state.resultUnit == "hits")
                    ) {
                        stringResource(R.string.game_hits, state.progress.value)
                    } else {
                        "${state.progress.value} ${resultUnitLabel(state.resultUnit)}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
                state.progress.extra?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                state.remainingSeconds?.let {
                    Text(
                        stringResource(R.string.game_time_remaining, formatDuration(it * 1_000L)),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
            Text(
                text = state.progress.rest?.toString() ?: state.targets.joinToString(" "),
                style = MaterialTheme.typography.displaySmall,
                color = Accent,
            )
        }
        if (state.resumed) {
            Text(
                stringResource(R.string.game_resumed_hint),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }

    if (paused) {
        PausedCard(viewModel)
        return
    }

    AppCard {
        Text(
            stringResource(R.string.game_visit, state.visitNumber),
            style = MaterialTheme.typography.titleMedium,
        )
        when (inputKind) {
            InputKind.TotalScore -> TotalDraft(state)
            InputKind.FieldPerDart -> FieldDraftRow(state, viewModel)
            InputKind.HitCount -> HitCountDraft(state, viewModel)
            else -> DraftRow(state, viewModel)
        }
        Box(modifier = Modifier.height(HintHeight)) {
            when {
                state.totalError != null -> Text(
                    state.totalError.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Negative,
                )
                state.bookingPending -> Text(
                    stringResource(R.string.game_booking_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }

    // Ohne von außen vorgegebenes Ziel (z. B. B7) legt erst die Zahlenwahl fest, wohin der
    // nächste Ringtastendruck zielt; ein wanderndes Ziel wie bei A10 oder B6 braucht das nicht.
    if (inputKind == InputKind.FieldPerDart && target == null) {
        AppCard {
            Text(stringResource(R.string.game_target), style = MaterialTheme.typography.titleMedium)
            NumberChips(selected = state.pendingFieldSegment, onSelect = viewModel::selectFieldNumber)
        }
    }

    when (inputKind) {
        InputKind.TotalScore -> TotalScoreKeys(state, viewModel)
        InputKind.FieldPerDart -> FieldKeys(state, viewModel)
        InputKind.HitCount -> HitCountKeys(state, viewModel)
        else -> CategoryKeys(state, target, viewModel)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = viewModel::undo,
            enabled = state.canUndo || state.hasOpenDraft,
            modifier = Modifier.weight(1f),
        ) { Text(stringResource(R.string.game_undo)) }
        OutlinedButton(onClick = viewModel::pause, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.game_pause))
        }
    }

    state.pendingDartCount?.let { DartCountDialog(state, viewModel) }
}

@Composable
private fun resultUnitLabel(unit: String?): String = when (unit) {
    "points" -> stringResource(R.string.unit_points)
    "darts" -> stringResource(R.string.unit_darts)
    "streak" -> stringResource(R.string.unit_streak)
    "groups" -> stringResource(R.string.unit_groups)
    "rounds" -> stringResource(R.string.unit_rounds)
    "checkouts" -> stringResource(R.string.unit_checkouts)
    // Bisher kam "hits" nur bei CategoryPerDart/HitCount vor, wo der Sonderfall oben in
    // PlaySection/ResultSection schon vorher greift. D8 (FieldPerDart) braucht die Beschriftung
    // aber auch hier.
    "hits" -> stringResource(R.string.unit_hits)
    else -> unit.orEmpty()
}

@Composable
private fun PausedCard(viewModel: TrainingSessionViewModel) {
    AppCard {
        Text(stringResource(R.string.game_paused_title), style = MaterialTheme.typography.titleMedium)
        Button(onClick = viewModel::continuePlaying, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.game_continue))
        }
        OutlinedButton(onClick = viewModel::requestExit, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.game_exit_confirm))
        }
    }
}

@Composable
private fun DraftRow(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        state.draft.forEachIndexed { index, category ->
            val selected = state.selectedSlot == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) Accent else InputSurface)
                    .clickable { viewModel.selectSlot(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = category?.let { stringResource(it.labelRes()) }
                        ?: stringResource(R.string.game_dart_empty),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) Background else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        if (state.draftComplete) {
            TextButton(onClick = viewModel::bookNow) { Text(stringResource(R.string.game_book_now)) }
        }
    }
}

/**
 * Die Tasten richten sich nach [TrainingSessionUiState.categoryOptions]: A2 zeigt Treffer, beide
 * Nachbarn und Fehlwurf, C4 zusätzlich innen und außen, D3 zusätzlich Doppel (eine Fläche mehr
 * als C4, siehe [HitCategory.DoubleMiss]), Übungen ohne Nachbarkonzept (z. B. B1, B3, B5, B9, B10,
 * C2, C10, C11, D1, D4) nur Treffer und Fehlwurf (docs/TRAINING_GAMES.md).
 */
@Composable
private fun CategoryKeys(
    state: TrainingSessionUiState,
    target: Int?,
    viewModel: TrainingSessionViewModel,
) {
    val options = state.categoryOptions
    val neighbours = target?.takeIf { it in 1..20 }?.let { DartBoard.neighboursOf(it) }

    // Treffer oben und über die ganze Breite: die mit Abstand häufigste Eingabe.
    if (HitCategory.Hit in options) {
        CategoryKey(
            label = stringResource(R.string.category_hit),
            hint = target?.toString(),
            highlighted = true,
            onClick = { viewModel.pressCategory(HitCategory.Hit) },
        )
    }
    // Bullseye und äußeres Bull (E1, E5): zwei gleichrangige Treffer statt einem einzelnen Ziel.
    val bullKeys = listOf(HitCategory.Bullseye, HitCategory.OuterBull).filter { it in options }
    if (bullKeys.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            bullKeys.forEach { category ->
                Box(modifier = Modifier.weight(1f)) {
                    CategoryKey(
                        label = stringResource(category.labelRes()),
                        hint = null,
                        onClick = { viewModel.pressCategory(category) },
                    )
                }
            }
        }
    }
    // Innen/außen (C4) oder innen/außen/Doppel (D3, eine Fläche mehr: zwischen Triple und Bande
    // liegen beim Triple großes Single und Doppel, beim Doppel nur die Bande).
    val innerOuterKeys = listOf(HitCategory.InnerMiss, HitCategory.OuterMiss, HitCategory.DoubleMiss)
        .filter { it in options }
    if (innerOuterKeys.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            innerOuterKeys.forEach { category ->
                Box(modifier = Modifier.weight(1f)) {
                    CategoryKey(
                        label = stringResource(category.labelRes()),
                        hint = null,
                        onClick = { viewModel.pressCategory(category) },
                    )
                }
            }
        }
    }
    if (HitCategory.LeftNeighbour in options && HitCategory.RightNeighbour in options) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(
                    label = stringResource(R.string.category_left),
                    hint = neighbours?.left?.toString(),
                    onClick = { viewModel.pressCategory(HitCategory.LeftNeighbour) },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(
                    label = stringResource(R.string.category_right),
                    hint = neighbours?.right?.toString(),
                    onClick = { viewModel.pressCategory(HitCategory.RightNeighbour) },
                )
            }
        }
    }
    if (HitCategory.OtherMiss in options) {
        CategoryKey(
            label = stringResource(R.string.category_other),
            hint = null,
            onClick = { viewModel.pressCategory(HitCategory.OtherMiss) },
        )
    }
}

@Composable
private fun CategoryKey(
    label: String,
    hint: String?,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        colors = if (highlighted) {
            ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background)
        } else {
            // contentColor explizit setzen: InputSurface ist keiner der Theme-Rollen gleich, sonst
            // bleibt der Text kontrastarm und die Taste wirkt wie deaktiviert (Issue #9).
            ButtonDefaults.buttonColors(containerColor = InputSurface, contentColor = TextPrimary)
        },
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            if (hint != null) {
                Text(hint, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// --- Gesamtscore-Eingabe (A5, A6, A11, A12) ----------------------------------------------------

@Composable
private fun TotalDraft(state: TrainingSessionUiState) {
    Text(
        text = state.totalDraft.ifEmpty { stringResource(R.string.game_total_empty) },
        style = MaterialTheme.typography.displaySmall,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun TotalScoreKeys(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { digits ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                digits.forEach { digit ->
                    Box(modifier = Modifier.weight(1f)) {
                        CategoryKey(digit.toString(), hint = null, onClick = { viewModel.typeDigit(digit) })
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(stringResource(R.string.test_delete), hint = null, onClick = viewModel::deleteDigit)
            }
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey("0", hint = null, onClick = { viewModel.typeDigit(0) })
            }
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(
                    stringResource(R.string.test_confirm),
                    hint = null,
                    highlighted = true,
                    onClick = viewModel::confirmTotal,
                )
            }
        }
        if (state.supportsBust) {
            CategoryKey(stringResource(R.string.test_bust), hint = null, onClick = viewModel::pressBust)
        }
    }
}

@Composable
private fun DartCountDialog(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    AlertDialog(
        onDismissRequest = viewModel::dismissDartCount,
        title = { Text(stringResource(R.string.game_pick_darts)) },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..state.maxTotalDarts).forEach { darts ->
                    TextButton(onClick = { viewModel.pickDartCount(darts) }) { Text(darts.toString()) }
                }
            }
        },
        confirmButton = {},
    )
}

// --- Feld-pro-Dart-Eingabe (A10) ----------------------------------------------------------------

@Composable
private fun FieldDraftRow(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        state.fieldDraft.forEachIndexed { index, field ->
            val selected = state.selectedFieldSlot == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) Accent else InputSurface)
                    .clickable { viewModel.selectFieldSlot(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = field?.label ?: stringResource(R.string.game_dart_empty),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) Background else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        if (state.fieldDraftComplete) {
            TextButton(onClick = viewModel::bookNow) { Text(stringResource(R.string.game_book_now)) }
        }
    }
}

@Composable
private fun FieldKeys(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    // Bull hat keine Ringe: "Bull" als Ziellabel (E6) braucht eigene Tasten statt Triple/Single/Double.
    val slot = state.selectedFieldSlot ?: state.fieldDraft.indexOfFirst { it == null }
    val isBullTarget = state.targets.getOrNull(slot) == TrainingSessionViewModel.BULL_TARGET_LABEL
    if (isBullTarget) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(
                    label = stringResource(R.string.category_bullseye),
                    hint = null,
                    highlighted = true,
                    onClick = { viewModel.pressRing(2) },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(
                    label = stringResource(R.string.category_outer_bull),
                    hint = null,
                    onClick = { viewModel.pressRing(1) },
                )
            }
        }
    } else {
        CategoryKey(
            label = stringResource(R.string.test_triple),
            hint = null,
            highlighted = true,
            onClick = { viewModel.pressRing(3) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(stringResource(R.string.game_ring_single), hint = null, onClick = { viewModel.pressRing(1) })
            }
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(stringResource(R.string.test_double), hint = null, onClick = { viewModel.pressRing(2) })
            }
        }
    }
    CategoryKey(
        label = stringResource(R.string.test_miss),
        hint = null,
        onClick = { viewModel.pressRing(0) },
    )
}

// --- Trefferzahl-Eingabe (C1, C5, C7, C10) -------------------------------------------------------

@Composable
private fun HitCountDraft(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = state.hitCountDraft?.toString() ?: stringResource(R.string.game_dart_empty),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.weight(1f),
        )
        if (state.hitCountDraft != null) {
            TextButton(onClick = viewModel::bookNow) { Text(stringResource(R.string.game_book_now)) }
        }
    }
}

@Composable
private fun HitCountKeys(state: TrainingSessionUiState, viewModel: TrainingSessionViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        (0..state.maxHitCount).forEach { count ->
            Box(modifier = Modifier.weight(1f)) {
                CategoryKey(
                    label = count.toString(),
                    hint = null,
                    highlighted = count == state.hitCountDraft,
                    onClick = { viewModel.pressHitCount(count) },
                )
            }
        }
    }
}

@Composable
private fun ResultSection(
    state: TrainingSessionUiState,
    viewModel: TrainingSessionViewModel,
    onClose: () -> Unit,
) {
    val result = state.resultValue ?: 0
    val darts = state.progress.dartsThrown
    val counts = state.categoryCounts()
    // Rekord ist der Stand vor dieser Einheit: So ist "neuer Rekord" eine echte Aussage. Bei A6
    // ist weniger besser, darum entscheidet lowerIsBetter statt eines festen Vergleichs.
    val previous = state.record
    val isNewRecord = previous == null ||
        if (state.lowerIsBetter) result < previous else result > previous

    AppCard {
        Text(stringResource(R.string.game_result_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text = result.toString(),
            style = MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        // E1/E5: das Ergebnis sind echte Bullpunkte (0/25/50 je Dart), keine Trefferzahl – die
        // Quote "Treffer von Darts" unten würde über 100 % steigen und ist hier sinnlos.
        val isBullPoints = HitCategory.Bullseye in state.categoryOptions || HitCategory.OuterBull in state.categoryOptions
        if (isBullPoints) {
            Text(
                stringResource(
                    R.string.game_result_bull_breakdown,
                    counts[HitCategory.Bullseye] ?: 0,
                    counts[HitCategory.OuterBull] ?: 0,
                    counts[HitCategory.OtherMiss] ?: 0,
                ),
                color = TextSecondary,
            )
            // E4 Bull Streak: das Ergebnis ist die längste Serie, keine Trefferzahl von allen Darts
            // – dieselbe Quote wäre hier ebenso unpassend wie bei E1/E5.
        } else if (state.resultUnit != "streak" &&
            (state.inputKind == InputKind.CategoryPerDart || state.resultUnit == "hits")
        ) {
            // C1, C5, C7 und C10 zählen Treffer wie A2, aber ohne Einordnung je Dart
            // (InputKind.HitCount): Die Fehlerverteilung darunter braucht eine Kategorie je Dart
            // und bleibt deshalb bei ihnen aus.
            Text(stringResource(R.string.game_result_hits, result, darts))
            if (darts > 0) {
                Text(
                    stringResource(R.string.game_result_rate, result * 100 / darts),
                    color = TextSecondary,
                )
            }
            if (state.inputKind == InputKind.CategoryPerDart) {
                // C4 kennt innen/außen statt der Nachbarfelder, D3 zusätzlich Doppel als eigene
                // Kategorie (docs/TRAINING_GAMES.md, C4, D3).
                if (HitCategory.DoubleMiss in state.categoryOptions) {
                    Text(
                        stringResource(
                            R.string.game_result_misses_d3,
                            counts[HitCategory.InnerMiss] ?: 0,
                            counts[HitCategory.OuterMiss] ?: 0,
                            counts[HitCategory.DoubleMiss] ?: 0,
                            counts[HitCategory.OtherMiss] ?: 0,
                        ),
                        color = TextSecondary,
                    )
                } else if (HitCategory.InnerMiss in state.categoryOptions) {
                    Text(
                        stringResource(
                            R.string.game_result_misses_c4,
                            counts[HitCategory.InnerMiss] ?: 0,
                            counts[HitCategory.OuterMiss] ?: 0,
                            counts[HitCategory.OtherMiss] ?: 0,
                        ),
                        color = TextSecondary,
                    )
                } else {
                    Text(
                        stringResource(
                            R.string.game_result_misses,
                            counts[HitCategory.LeftNeighbour] ?: 0,
                            counts[HitCategory.RightNeighbour] ?: 0,
                            counts[HitCategory.OtherMiss] ?: 0,
                        ),
                        color = TextSecondary,
                    )
                }
            }
        } else {
            Text(resultUnitLabel(state.resultUnit), color = TextSecondary)
        }
        Text(stringResource(R.string.game_result_duration, formatDuration(state.playedMillis)), color = TextSecondary)
        when {
            isNewRecord -> Text(stringResource(R.string.game_result_record_new), color = Accent)
            else -> Text(stringResource(R.string.game_result_record_old, previous ?: 0), color = TextSecondary)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = viewModel::playAgain,
            modifier = Modifier.weight(1f),
        ) { Text(stringResource(R.string.game_result_again)) }
        Button(onClick = onClose, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.game_result_done))
        }
    }
}

/**
 * Die Erklärung zur Übung. Sie liegt hier und nicht im Katalog, damit die Spiellogik ohne
 * Android-Ressourcen auskommt und für sich getestet werden kann.
 */
private fun infoRes(gameId: String): Int? = when (gameId) {
    "A2" -> R.string.game_info_target_practice
    "A5" -> R.string.game_info_highscore
    "A6" -> R.string.game_info_x01_countdown
    "A11" -> R.string.game_info_first_nine
    "A12" -> R.string.game_info_consistency
    "A10" -> R.string.game_info_scoring_switch
    "B1" -> R.string.game_info_around_the_clock
    "B3" -> R.string.game_info_big_singles
    "B5" -> R.string.game_info_single_challenge
    "B6" -> R.string.game_info_switch_training
    "B7" -> R.string.game_info_grouping
    "B9" -> R.string.game_info_number_master
    "B10" -> R.string.game_info_perfect_round
    "C1" -> R.string.game_info_bobs27
    "C2" -> R.string.game_info_around_the_clock_doubles
    "C4" -> R.string.game_info_double_practice
    "C5" -> R.string.game_info_favourite_doubles
    "C7" -> R.string.game_info_doubles_lock
    "C9" -> R.string.game_info_double_chain
    "C10" -> R.string.game_info_doubles_tour
    "C11" -> R.string.game_info_double_pressure
    "D1" -> R.string.game_info_around_the_clock_triples
    "D3" -> R.string.game_info_triple_practice
    "D4" -> R.string.game_info_power_scoring
    "D5" -> R.string.game_info_triple_switch
    "D7" -> R.string.game_info_triple_lock
    "D8" -> R.string.game_info_triple_challenge
    "E1" -> R.string.game_info_bull_practice
    "E4" -> R.string.game_info_bull_streak
    "E5" -> R.string.game_info_bull_scoring
    "E6" -> R.string.game_info_bull_switch
    "F1" -> R.string.game_info_checkout_practice
    "F2" -> R.string.game_info_checkout_sprint
    "F3" -> R.string.game_info_catch_forty
    "F4" -> R.string.game_info_two_dart_finishes
    "F5" -> R.string.game_info_three_dart_finishes
    "F8" -> R.string.game_info_random_checkout
    "F9" -> R.string.game_info_checkout_ladder
    "F11" -> R.string.game_info_mid_finishes
    "F14" -> R.string.game_info_favourite_finishes
    else -> null
}

/** Dauer als mm:ss. Stunden sind bei einer Übung nicht zu erwarten. */
private fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

private fun HitCategory.labelRes(): Int = when (this) {
    HitCategory.Hit -> R.string.category_hit
    HitCategory.LeftNeighbour -> R.string.category_left
    HitCategory.RightNeighbour -> R.string.category_right
    HitCategory.OtherMiss -> R.string.category_other
    HitCategory.InnerMiss -> R.string.category_inner
    HitCategory.OuterMiss -> R.string.category_outer
    HitCategory.DoubleMiss -> R.string.category_double
    HitCategory.OuterBull -> R.string.category_outer_bull
    HitCategory.Bullseye -> R.string.category_bullseye
}

@Composable
private fun RejectReason.text(): String = stringResource(
    when (this) {
        RejectReason.NotReachable -> R.string.test_error_not_reachable
        RejectReason.ExceedsRest -> R.string.test_error_exceeds_rest
        RejectReason.LeavesOne -> R.string.test_error_leaves_one
        RejectReason.CannotFinish -> R.string.test_error_cannot_finish
        RejectReason.BustNotPossible -> R.string.test_error_bust_not_possible
    },
)
