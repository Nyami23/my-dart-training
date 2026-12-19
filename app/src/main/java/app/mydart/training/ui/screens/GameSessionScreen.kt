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
import app.mydart.training.logic.game.HitCategory
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.ChoiceChip
import app.mydart.training.ui.SessionPhase
import app.mydart.training.ui.TrainingSessionUiState
import app.mydart.training.ui.TrainingSessionViewModel
import app.mydart.training.ui.theme.Accent
import app.mydart.training.ui.theme.Background
import app.mydart.training.ui.theme.InputSurface
import app.mydart.training.ui.theme.TextSecondary

/** Höhe der Hinweiszeile, damit die Tasten beim Wechsel des Hinweises nicht springen. */
private val HintHeight = 24.dp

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
            Text(stringResource(info), style = MaterialTheme.typography.bodyMedium)
        }
    }
    AppCard {
        Text(stringResource(R.string.game_target), style = MaterialTheme.typography.titleMedium)
        // Alle Zahlen wählbar: A2 erlaubt Ziele 1–20 (docs/TRAINING_GAMES.md).
        NumberChips(selected = state.settings.target, onSelect = viewModel::setTarget)
        state.settings.plannedDarts?.let {
            Text(
                text = "${stringResource(R.string.game_darts)}: $it",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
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
                    text = stringResource(R.string.game_hits, state.progress.value),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = state.targets.joinToString(" "),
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
        DraftRow(state, viewModel)
        Box(modifier = Modifier.height(HintHeight)) {
            if (state.bookingPending) {
                Text(
                    stringResource(R.string.game_booking_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }

    CategoryKeys(state, target, viewModel)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = viewModel::undo,
            enabled = state.canUndo || state.draft.any { it != null },
            modifier = Modifier.weight(1f),
        ) { Text(stringResource(R.string.game_undo)) }
        OutlinedButton(onClick = viewModel::pause, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.game_pause))
        }
    }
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

@Composable
private fun CategoryKeys(
    state: TrainingSessionUiState,
    target: Int?,
    viewModel: TrainingSessionViewModel,
) {
    val neighbours = target?.takeIf { it in 1..20 }?.let { DartBoard.neighboursOf(it) }

    // Treffer oben und über die ganze Breite: die mit Abstand häufigste Eingabe.
    CategoryKey(
        label = stringResource(R.string.category_hit),
        hint = target?.toString(),
        highlighted = true,
        onClick = { viewModel.pressCategory(HitCategory.Hit) },
    )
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
    CategoryKey(
        label = stringResource(R.string.category_other),
        hint = null,
        onClick = { viewModel.pressCategory(HitCategory.OtherMiss) },
    )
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
            ButtonDefaults.buttonColors(containerColor = InputSurface)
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

@Composable
private fun ResultSection(
    state: TrainingSessionUiState,
    viewModel: TrainingSessionViewModel,
    onClose: () -> Unit,
) {
    val result = state.resultValue ?: 0
    val darts = state.progress.dartsThrown
    val counts = state.categoryCounts()

    AppCard {
        Text(stringResource(R.string.game_result_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text = result.toString(),
            style = MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(stringResource(R.string.game_result_hits, result, darts))
        if (darts > 0) {
            Text(
                stringResource(R.string.game_result_rate, result * 100 / darts),
                color = TextSecondary,
            )
        }
        Text(
            stringResource(
                R.string.game_result_misses,
                counts[HitCategory.LeftNeighbour] ?: 0,
                counts[HitCategory.RightNeighbour] ?: 0,
                counts[HitCategory.OtherMiss] ?: 0,
            ),
            color = TextSecondary,
        )
        Text(stringResource(R.string.game_result_duration, formatDuration(state.playedMillis)), color = TextSecondary)
        // Rekord ist der Stand vor dieser Einheit: So ist "neuer Rekord" eine echte Aussage.
        val previous = state.record
        when {
            previous == null || result > previous ->
                Text(stringResource(R.string.game_result_record_new), color = Accent)
            else -> Text(stringResource(R.string.game_result_record_old, previous), color = TextSecondary)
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
    "A2", "A3", "A4" -> R.string.game_info_target_practice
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
    HitCategory.InnerMiss -> R.string.category_other
    HitCategory.OuterMiss -> R.string.category_other
}
