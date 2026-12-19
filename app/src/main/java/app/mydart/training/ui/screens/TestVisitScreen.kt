package app.mydart.training.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.mydart.training.R
import app.mydart.training.data.Hand
import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.Visit
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.ChoiceChip
import app.mydart.training.ui.InputMode
import app.mydart.training.ui.Multiplier
import app.mydart.training.ui.TestVisitUiState
import app.mydart.training.ui.TestVisitViewModel
import app.mydart.training.ui.theme.Accent
import app.mydart.training.ui.theme.Background
import app.mydart.training.ui.theme.CardSurface
import app.mydart.training.ui.theme.InputSurface
import app.mydart.training.ui.theme.Negative
import app.mydart.training.ui.theme.Positive
import app.mydart.training.ui.theme.TextPrimary
import app.mydart.training.ui.theme.TextSecondary

private val KeyHeight = 52.dp
private val KeySpacing = 6.dp
private val ActionColumnWidth = 76.dp
private val StatusLineHeight = 36.dp

/**
 * Testbildschirm der Version 0.3.0: eine Aufnahme eingeben, einzelne Darts ersetzen und zurücknehmen.
 * Noch kein Spiel. Die Tastenseite folgt dem Layout aus dem Profil (docs/UI_UX.md, Eingabe).
 */
@Composable
fun TestVisitScreen(
    layoutHand: Hand,
    onBack: () -> Unit,
    viewModel: TestVisitViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        // Enge Abstände: Im Gesamtscore-Modus, der Voreinstellung, sind Rest, Eingabe und
        // Tasten damit ohne Scrollen zusammen sichtbar. Bei Einzeldarts braucht die größere
        // Tastatur mehr Platz, dort bleibt ein Stück Wischen.
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.test_back)) }
            Text(stringResource(R.string.test_title), style = MaterialTheme.typography.titleLarge)
        }

        RestCard(state, viewModel)
        if (state.mode == InputMode.Darts) DraftCard(state, viewModel) else TotalDisplay(state)
        state.error?.let { Text(it.text(), color = Negative, style = MaterialTheme.typography.bodyMedium) }

        if (state.mode == InputMode.Darts) DartsKeypad(state, viewModel, layoutHand) else TotalKeypad(viewModel)
        Row(horizontalArrangement = Arrangement.spacedBy(KeySpacing), modifier = Modifier.fillMaxWidth()) {
            KeyButton(
                label = stringResource(R.string.test_bust),
                enabled = state.bustPossible,
                modifier = Modifier.weight(1f),
                onClick = viewModel::pressBust,
            )
            KeyButton(
                label = stringResource(R.string.test_undo),
                enabled = state.history.isNotEmpty() || state.draft.isNotEmpty() ||
                    state.draftBust || state.totalText.isNotEmpty(),
                modifier = Modifier.weight(1f),
                onClick = viewModel::undo,
            )
        }

        HistoryCard(state.history)
    }
}

@Composable
private fun RestCard(state: TestVisitUiState, viewModel: TestVisitViewModel) {
    AppCard {
        // Einstellungen oben, der Rest darunter: Der Rest ist die Zahl, auf die man
        // während des Spiels schaut, und steht deshalb groß und mittig für sich.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            ChoiceChip(
                selected = state.rule == FinishRule.DoubleOut,
                label = stringResource(R.string.test_rule_double_out),
                onClick = { viewModel.setRule(FinishRule.DoubleOut) },
            )
            ChoiceChip(
                selected = state.rule == FinishRule.SingleOut,
                label = stringResource(R.string.test_rule_single_out),
                onClick = { viewModel.setRule(FinishRule.SingleOut) },
            )
            TextButton(onClick = viewModel::restart) { Text(stringResource(R.string.test_restart)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip(
                selected = state.mode == InputMode.Darts,
                label = stringResource(R.string.test_mode_darts),
                onClick = { viewModel.setMode(InputMode.Darts) },
            )
            ChoiceChip(
                selected = state.mode == InputMode.Total,
                label = stringResource(R.string.test_mode_total),
                onClick = { viewModel.setMode(InputMode.Total) },
            )
        }
        Text(
            text = stringResource(R.string.test_rest),
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        // Live-Rest: zeigt schon während der Eingabe, wo der Rest nach dieser Aufnahme stünde.
        Text(
            text = state.draftVisit.restAfter.toString(),
            style = MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun DraftCard(state: TestVisitUiState, viewModel: TestVisitViewModel) {
    val visit = state.draftVisit
    AppCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(3) { index ->
                DartSlot(
                    label = state.draft.getOrNull(index)?.label,
                    selected = state.selectedSlot == index,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectSlot(index) },
                )
            }
        }
        // Summe und "Jetzt buchen" teilen sich eine Zeile, damit die Karte flach bleibt
        // und die Tasten darunter ohne Scrollen erreichbar sind.
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.test_draft_sum, visit.score),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            if (state.draftFinished) {
                TextButton(onClick = viewModel::bookNow) { Text(stringResource(R.string.test_book_now)) }
            }
        }
        // Feste Höhe, damit die Tasten darunter nicht springen, wenn der Hinweis wechselt.
        Box(modifier = Modifier.height(StatusLineHeight)) { DraftStatus(state, visit) }
    }
}

/** Eine Zeile Rückmeldung zur laufenden Aufnahme: Ersetzen, Bust, Checkout oder Buchungshinweis. */
@Composable
private fun DraftStatus(state: TestVisitUiState, visit: Visit) {
    when {
        state.selectedSlot != null ->
            Text(stringResource(R.string.test_replace_hint), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        !state.draftFinished -> Unit
        visit.outcome == VisitOutcome.Bust -> Text(
            stringResource(R.string.test_outcome_bust, visit.restBefore),
            color = Negative,
            style = MaterialTheme.typography.titleMedium,
        )
        visit.outcome == VisitOutcome.Checkout -> Text(
            stringResource(R.string.test_outcome_checkout),
            color = Positive,
            style = MaterialTheme.typography.titleMedium,
        )
        else -> Text(
            stringResource(R.string.test_booking_hint),
            color = TextSecondary,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun DartSlot(label: String?, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .background(InputSurface)
            .border(if (selected) BorderStroke(2.dp, Accent) else BorderStroke(0.dp, InputSurface), shape)
            // Nur belegte Slots sind antippbar: Es gibt nichts zu ersetzen, wo noch nichts geworfen wurde.
            .clickable(enabled = label != null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label ?: "–", style = MaterialTheme.typography.titleLarge, color = if (label == null) TextSecondary else TextPrimary)
    }
}

@Composable
private fun TotalDisplay(state: TestVisitUiState) {
    AppCard {
        Text(
            text = state.totalText.ifEmpty { "–" },
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Tasten 1–20 als Raster, die Sonderfelder (Double, Triple, 25, 50, Miss) in einer Spalte.
 * Die Spalte liegt auf der Seite der Wurfhand (Profil, "Tastenlayout"), damit der Daumen sie erreicht.
 */
@Composable
private fun DartsKeypad(state: TestVisitUiState, viewModel: TestVisitViewModel, layoutHand: Hand) {
    val prefix = when (state.multiplier) {
        Multiplier.Single -> ""
        Multiplier.Double -> "D"
        Multiplier.Triple -> "T"
    }
    val actionColumn: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(KeySpacing), modifier = Modifier.width(ActionColumnWidth)) {
            KeyButton(
                label = stringResource(R.string.test_double),
                selected = state.multiplier == Multiplier.Double,
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.toggleMultiplier(Multiplier.Double) },
            )
            KeyButton(
                label = stringResource(R.string.test_triple),
                selected = state.multiplier == Multiplier.Triple,
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.toggleMultiplier(Multiplier.Triple) },
            )
            KeyButton("25", Modifier.fillMaxWidth(), onClick = viewModel::pressOuterBull)
            KeyButton("50", Modifier.fillMaxWidth(), onClick = viewModel::pressBull)
            KeyButton(stringResource(R.string.test_miss), Modifier.fillMaxWidth(), onClick = viewModel::pressMiss)
        }
    }
    val numberGrid: @Composable (Modifier) -> Unit = { modifier ->
        Column(verticalArrangement = Arrangement.spacedBy(KeySpacing), modifier = modifier) {
            (1..20).chunked(4).forEach { rowNumbers ->
                Row(horizontalArrangement = Arrangement.spacedBy(KeySpacing), modifier = Modifier.fillMaxWidth()) {
                    rowNumbers.forEach { number ->
                        KeyButton("$prefix$number", Modifier.weight(1f), onClick = { viewModel.pressNumber(number) })
                    }
                }
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(KeySpacing), modifier = Modifier.fillMaxWidth()) {
        if (layoutHand == Hand.Left) actionColumn()
        numberGrid(Modifier.weight(1f))
        if (layoutHand == Hand.Right) actionColumn()
    }
}

@Composable
private fun TotalKeypad(viewModel: TestVisitViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(KeySpacing), modifier = Modifier.fillMaxWidth()) {
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { digits ->
            Row(horizontalArrangement = Arrangement.spacedBy(KeySpacing), modifier = Modifier.fillMaxWidth()) {
                digits.forEach { digit ->
                    KeyButton(digit.toString(), Modifier.weight(1f), onClick = { viewModel.typeDigit(digit) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(KeySpacing), modifier = Modifier.fillMaxWidth()) {
            KeyButton(stringResource(R.string.test_delete), Modifier.weight(1f), onClick = viewModel::deleteDigit)
            KeyButton("0", Modifier.weight(1f), onClick = { viewModel.typeDigit(0) })
            KeyButton(stringResource(R.string.test_confirm), Modifier.weight(1f), selected = true, onClick = viewModel::confirmTotal)
        }
    }
}

@Composable
private fun HistoryCard(history: List<Visit>) {
    AppCard {
        Text(stringResource(R.string.test_history_title), style = MaterialTheme.typography.titleMedium)
        if (history.isEmpty()) {
            Text(stringResource(R.string.test_history_empty), color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
        // Nur die letzten drei, neueste zuerst (docs/UI_UX.md: letzte drei Aufnahmen).
        history.takeLast(3).reversed().forEach { visit ->
            Text(visit.describe(), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Visit.describe(): String {
    val input = darts?.joinToString(" ") { it.label } ?: stringResource(R.string.test_history_total)
    val outcomeText = when (outcome) {
        VisitOutcome.Normal -> stringResource(R.string.test_history_normal, score, restAfter)
        VisitOutcome.Bust -> stringResource(R.string.test_history_bust, restAfter)
        VisitOutcome.Checkout -> stringResource(R.string.test_history_checkout, score)
    }
    return "$input · $outcomeText"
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

@Composable
private fun KeyButton(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(KeyHeight),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Accent else InputSurface,
            contentColor = if (selected) Background else TextPrimary,
            disabledContainerColor = CardSurface,
            disabledContentColor = TextSecondary,
        ),
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, maxLines = 1)
    }
}
