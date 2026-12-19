package app.mydart.training.ui.screens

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
 * Trainingsbereich. Die Übungen selbst kommen mit 0.4.0, bis dahin gibt es nur die Testaufnahme,
 * mit der sich die Eingabe (Roadmap 0.3.0) ausprobieren lässt.
 */
@Composable
fun TrainingScreen(onOpenTestVisit: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.nav_training), style = MaterialTheme.typography.headlineMedium)
        AppCard {
            Text(
                stringResource(R.string.placeholder_training),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            NotImplementedBadge("0.4.0")
        }
        AppCard {
            Text(stringResource(R.string.training_test_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.training_test_text),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Button(onClick = onOpenTestVisit) { Text(stringResource(R.string.training_test_open)) }
        }
    }
}
