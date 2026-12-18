package app.mydart.training.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.NotImplementedBadge
import app.mydart.training.ui.theme.TextSecondary

/**
 * Platzhalter für Bereiche, die in dieser Version noch nicht gebaut sind.
 * Zeigt klar, dass der Bereich fehlt und in welcher Roadmap-Version er kommt (docs/ROADMAP.md).
 */
@Composable
fun PlaceholderScreen(
    @StringRes title: Int,
    @StringRes description: Int,
    plannedVersion: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(title), style = MaterialTheme.typography.headlineMedium)
        AppCard {
            Text(
                stringResource(description),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            NotImplementedBadge(plannedVersion)
        }
    }
}
