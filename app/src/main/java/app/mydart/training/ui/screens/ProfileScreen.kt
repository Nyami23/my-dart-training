package app.mydart.training.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.AppLanguage
import app.mydart.training.LanguageManager
import app.mydart.training.R
import app.mydart.training.data.Profile
import app.mydart.training.logic.NicknameCheck
import app.mydart.training.logic.PreferredDoubles
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.ChoiceChip
import app.mydart.training.ui.EffectLaterBadge
import app.mydart.training.ui.ProfileViewModel
import app.mydart.training.ui.SwitchRow
import app.mydart.training.ui.theme.TextSecondary

/**
 * Profil und Einstellungen (docs/UI_UX.md, "Profil und Einstellungen"). Jede Änderung wird sofort gespeichert.
 * Sicherung, Wiederherstellung und Exporte kommen später (0.10.0), Trainingsvorgaben mit den Übungen.
 */
@Composable
fun ProfileScreen(profile: Profile, viewModel: ProfileViewModel) {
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
            // Eigener Textzustand, damit ein ungültiger Zwischenstand (z. B. leer beim Neutippen)
            // nicht gespeichert wird und den letzten gültigen Namen nicht überschreibt.
            var nickname by rememberSaveable { mutableStateOf(profile.nickname) }
            var check by rememberSaveable { mutableStateOf(NicknameCheck.Ok) }
            OutlinedTextField(
                value = nickname,
                onValueChange = {
                    nickname = it
                    check = viewModel.updateNickname(it)
                },
                label = { Text(stringResource(R.string.profile_nickname_label)) },
                isError = check != NicknameCheck.Ok,
                supportingText = check.errorText()?.let { message -> { Text(message) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        AppCard {
            SectionTitle(stringResource(R.string.profile_throwing_hand_title))
            HandChoice(profile.throwingHand, viewModel::updateThrowingHand)
        }

        AppCard {
            SectionTitle(stringResource(R.string.profile_level_title))
            Text(
                stringResource(R.string.profile_level_text),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            StartLevelChoice(profile.startLevel, viewModel::updateStartLevel)
        }

        AppCard {
            SectionTitle(stringResource(R.string.profile_language_title))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { language ->
                    ChoiceChip(
                        selected = language == currentLanguage,
                        label = stringResource(language.label()),
                        onClick = { LanguageManager.set(context, language) },
                    )
                }
            }
        }

        AppCard {
            SectionTitle(stringResource(R.string.profile_training_title))
            EffectLaterBadge()

            Text(stringResource(R.string.profile_layout_title), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.profile_layout_text),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            HandChoice(profile.layoutHand, viewModel::updateLayoutHand)

            Text(stringResource(R.string.profile_doubles_title), style = MaterialTheme.typography.bodyLarge)
            val selectedDoubles = PreferredDoubles.decode(profile.preferredDoubles)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PreferredDoubles.all.forEach { double ->
                    ChoiceChip(
                        selected = double in selectedDoubles,
                        label = if (double == PreferredDoubles.BULL) {
                            stringResource(R.string.double_bull)
                        } else {
                            "D$double"
                        },
                        onClick = { viewModel.toggleDouble(double) },
                    )
                }
            }

            SwitchRow(
                title = stringResource(R.string.profile_finish_help_title),
                description = stringResource(R.string.profile_finish_help_text),
                checked = profile.finishHelp,
                onCheckedChange = viewModel::updateFinishHelp,
            )
            SwitchRow(
                title = stringResource(R.string.profile_concentration_title),
                description = stringResource(R.string.profile_concentration_text),
                checked = profile.concentrationMode,
                onCheckedChange = viewModel::updateConcentrationMode,
            )
            SwitchRow(
                title = stringResource(R.string.profile_countdown_title),
                description = stringResource(R.string.profile_countdown_text),
                checked = profile.countdownSound,
                onCheckedChange = viewModel::updateCountdownSound,
            )
        }

        AppCard {
            SectionTitle(stringResource(R.string.profile_about_title))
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
