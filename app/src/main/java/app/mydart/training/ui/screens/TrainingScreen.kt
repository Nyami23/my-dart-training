package app.mydart.training.ui.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.mydart.training.R
import app.mydart.training.logic.game.GameEntry
import app.mydart.training.logic.game.SkillGroup
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.TrainingCatalogUiState
import app.mydart.training.ui.theme.Accent
import app.mydart.training.ui.theme.TextSecondary

/**
 * Trainingsbereich: alle Übungen nach Fähigkeiten gruppiert (docs/TRAINING_GAMES.md).
 *
 * Übungen ohne Regelmodul stehen schon in der Liste, aber ohne Startmöglichkeit. So ist der
 * Umfang ehrlich sichtbar, statt später unvermittelt zu wachsen (docs/UI_UX.md, Leerzustände).
 */
@Composable
fun TrainingScreen(
    state: TrainingCatalogUiState,
    onOpenGame: (String) -> Unit,
    onResume: (Long) -> Unit,
    onEndRunning: (Long) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenTestVisit: () -> Unit,
    // Vom Rufer gehalten, damit die Position erhalten bleibt, wenn man eine Übung öffnet und ohne
    // Start wieder zurückgeht: Dieser Bildschirm selbst wird dabei aus der Komposition entfernt
    // und neu aufgebaut, ein hier selbst erzeugter Scroll-Status ginge also jedes Mal verloren.
    scrollState: ScrollState = rememberScrollState(),
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.nav_training), style = MaterialTheme.typography.headlineMedium)

        state.running?.let { running ->
            AppCard {
                Text(stringResource(R.string.training_resume_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.training_resume_text, nameOf(running.gameId)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onResume(running.id) }) {
                        Text(stringResource(R.string.training_resume_continue))
                    }
                    OutlinedButton(onClick = { onEndRunning(running.id) }) {
                        Text(stringResource(R.string.training_resume_end))
                    }
                }
            }
        }

        SkillGroup.entries.forEach { group ->
            val entries = state.groups[group].orEmpty()
            if (entries.isEmpty()) return@forEach
            Text(stringResource(group.titleRes()), style = MaterialTheme.typography.titleLarge)
            entries.forEach { entry ->
                GameRow(
                    entry = entry,
                    record = state.records[entry.id]?.best,
                    favorite = state.isFavorite(entry.id),
                    onOpen = { onOpenGame(entry.id) },
                    onToggleFavorite = { onToggleFavorite(entry.id) },
                )
            }
        }

        AppCard {
            Text(stringResource(R.string.training_test_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.training_test_text),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            TextButton(onClick = onOpenTestVisit) { Text(stringResource(R.string.training_test_open)) }
        }
    }
}

@Composable
private fun GameRow(
    entry: GameEntry,
    record: Int?,
    favorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val favoriteLabel = stringResource(
        if (favorite) R.string.training_favorite_remove else R.string.training_favorite_add,
    )
    AppCard(modifier = if (entry.playable) Modifier.clickable(onClick = onOpen) else Modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${entry.id} · ${entry.name}", style = MaterialTheme.typography.titleMedium)
                val subtitle = when {
                    !entry.playable -> stringResource(R.string.training_soon)
                    record != null -> stringResource(R.string.training_record_short, record)
                    else -> null
                }
                subtitle?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            IconButton(onClick = onToggleFavorite) {
                // Gefüllter und leerer Stern als Zeichen statt als Symbolsatz: Der Unterschied
                // liegt in der Form, nicht nur in der Farbe (docs/UI_UX.md). Die Symbolbibliothek
                // "extended" nur für ein Zeichen aufzunehmen wäre zu viel.
                Text(
                    text = if (favorite) "★" else "☆",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (favorite) Accent else TextSecondary,
                    modifier = Modifier.semantics {
                        contentDescription = favoriteLabel
                    },
                )
            }
        }
    }
}

private fun nameOf(gameId: String): String =
    app.mydart.training.logic.game.GameCatalog.find(gameId)?.name ?: gameId

internal fun SkillGroup.titleRes(): Int = when (this) {
    SkillGroup.Scoring -> R.string.skill_scoring
    SkillGroup.Singles -> R.string.skill_singles
    SkillGroup.Doubles -> R.string.skill_doubles
    SkillGroup.Triples -> R.string.skill_triples
    SkillGroup.Bull -> R.string.skill_bull
    SkillGroup.Checkout -> R.string.skill_checkout
}
