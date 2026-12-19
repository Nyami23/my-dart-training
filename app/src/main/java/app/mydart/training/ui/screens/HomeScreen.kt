package app.mydart.training.ui.screens

import androidx.annotation.StringRes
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.R
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.NotImplementedBadge
import app.mydart.training.ui.TrainingCatalogUiState
import app.mydart.training.ui.theme.Accent
import app.mydart.training.ui.theme.TextSecondary

/** Höchstzahl der Einträge auf der Startseite, damit sie kurz und überblickbar bleibt. */
private const val MaxHomeEntries = 5

/**
 * Startseite mit Rekorden und Favoriten (docs/UI_UX.md, "Navigation").
 * Ohne Daten zeigt jede Karte, was hier erscheint: keine Beispielwerte, die wie echte
 * Statistiken aussehen könnten.
 */
@Composable
fun HomeScreen(
    nickname: String,
    state: TrainingCatalogUiState,
    onOpenTraining: () -> Unit,
    onOpenGame: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
        )
        // Ohne Namen (Ersteinrichtung übersprungen) keine Begrüßung statt "Hallo, ".
        if (nickname.isNotEmpty()) {
            Text(
                text = stringResource(R.string.home_greeting, nickname),
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary,
            )
        }

        AppCard {
            Text(stringResource(R.string.home_start_title), style = MaterialTheme.typography.titleMedium)
            Text(
                // Nach der ersten Einheit wäre "noch keine Einheit" schlicht falsch.
                stringResource(
                    if (state.records.isEmpty()) R.string.home_start_text else R.string.home_start_text_again,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Button(onClick = onOpenTraining) { Text(stringResource(R.string.home_start_button)) }
        }

        AppCard {
            Text(stringResource(R.string.home_records_title), style = MaterialTheme.typography.titleMedium)
            val records = state.recordEntries.take(MaxHomeEntries)
            if (records.isEmpty()) {
                Text(
                    stringResource(R.string.home_records_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            } else {
                records.forEach { (entry, record) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("${entry.id} · ${entry.name}", modifier = Modifier.weight(1f))
                        Text(record.best.toString(), color = Accent)
                    }
                }
            }
        }

        AppCard {
            Text(stringResource(R.string.home_favorites_title), style = MaterialTheme.typography.titleMedium)
            val favorites = state.favorites.take(MaxHomeEntries)
            if (favorites.isEmpty()) {
                Text(
                    stringResource(R.string.home_favorites_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            } else {
                favorites.forEach { entry ->
                    Text(
                        text = "${entry.id} · ${entry.name}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = entry.playable) { onOpenGame(entry.id) }
                            .padding(vertical = 4.dp),
                        color = if (entry.playable) MaterialTheme.colorScheme.onSurface else TextSecondary,
                    )
                }
            }
        }

        EmptyStateCard(R.string.home_goals_title, R.string.home_goals_text, "0.8.0")
        EmptyStateCard(R.string.home_plan_title, R.string.home_plan_text, "0.8.0")
    }
}

@Composable
private fun EmptyStateCard(
    @StringRes title: Int,
    @StringRes text: Int,
    plannedVersion: String,
) {
    AppCard {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(text),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        NotImplementedBadge(plannedVersion)
    }
}
