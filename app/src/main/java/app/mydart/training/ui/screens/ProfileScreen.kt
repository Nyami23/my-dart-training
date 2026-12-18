package app.mydart.training.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.AppLanguage
import app.mydart.training.LanguageManager
import app.mydart.training.R
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.NotImplementedBadge
import app.mydart.training.ui.theme.Accent
import app.mydart.training.ui.theme.Background
import app.mydart.training.ui.theme.TextSecondary

/**
 * Profil in Version 0.1.0: nur Sprachwahl und App-Info.
 * Spielername, Wurfhand und weitere Einstellungen kommen mit 0.2.0 (docs/ROADMAP.md).
 */
@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    // Wird bei jedem Neuaufbau neu gelesen: das System startet die Activity nach einem Wechsel neu.
    val currentLanguage = LanguageManager.current(context)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.nav_profile), style = MaterialTheme.typography.headlineMedium)

        AppCard {
            Text(stringResource(R.string.profile_language_title), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { language ->
                    FilterChip(
                        selected = language == currentLanguage,
                        onClick = { LanguageManager.set(context, language) },
                        label = { Text(stringResource(language.label())) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Accent,
                            selectedLabelColor = Background,
                        ),
                    )
                }
            }
        }

        AppCard {
            Text(stringResource(R.string.profile_data_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.profile_data_text),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            NotImplementedBadge("0.2.0")
        }

        AppCard {
            Text(stringResource(R.string.profile_about_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.profile_about_version, appVersionName()),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
}

private fun AppLanguage.label(): Int = when (this) {
    AppLanguage.System -> R.string.language_system
    AppLanguage.German -> R.string.language_german
    AppLanguage.English -> R.string.language_english
}

@Composable
private fun appVersionName(): String {
    val context = LocalContext.current
    return context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
}
