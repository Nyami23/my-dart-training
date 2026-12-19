package app.mydart.training.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.R
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.NotImplementedBadge
import app.mydart.training.ui.theme.TextSecondary

/**
 * Startseite mit ehrlichen Leerzuständen (docs/UI_UX.md, "Navigation").
 * Es gibt noch keine Daten, daher zeigt jede Karte nur, was hier später erscheint.
 * Keine Beispieldaten, damit nichts wie eine echte Statistik aussieht.
 */
@Composable
fun HomeScreen(nickname: String, onOpenTraining: () -> Unit) {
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
                stringResource(R.string.home_start_text),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Button(onClick = onOpenTraining) { Text(stringResource(R.string.home_start_button)) }
        }

        EmptyStateCard(R.string.home_records_title, R.string.home_records_text, "0.4.0")
        EmptyStateCard(R.string.home_goals_title, R.string.home_goals_text, "0.8.0")
        EmptyStateCard(R.string.home_plan_title, R.string.home_plan_text, "0.8.0")
        EmptyStateCard(R.string.home_favorites_title, R.string.home_favorites_text, "0.4.0")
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
