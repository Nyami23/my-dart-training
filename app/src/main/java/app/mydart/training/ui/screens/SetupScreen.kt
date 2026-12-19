package app.mydart.training.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.R
import app.mydart.training.data.Hand
import app.mydart.training.data.StartLevel
import app.mydart.training.logic.NicknameCheck
import app.mydart.training.ui.AppCard
import app.mydart.training.ui.theme.TextSecondary

/**
 * Ersteinrichtung beim ersten Start: Spitzname, Wurfhand und Startniveau (docs/REQUIREMENTS.md).
 * Läuft ohne untere Navigation und lässt sich überspringen, alles ist später im Profil änderbar.
 */
@Composable
fun SetupScreen(
    onComplete: (nickname: String, hand: Hand, level: StartLevel) -> NicknameCheck,
    onSkip: () -> Unit,
) {
    var nickname by rememberSaveable { mutableStateOf("") }
    var hand by rememberSaveable { mutableStateOf(Hand.Right) }
    var level by rememberSaveable { mutableStateOf(StartLevel.Beginner) }
    // Fehler erst nach dem Versuch "Weiter" zeigen, nicht schon vor der ersten Eingabe.
    var check by rememberSaveable { mutableStateOf(NicknameCheck.Ok) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.setup_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.setup_intro), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

        AppCard {
            OutlinedTextField(
                value = nickname,
                onValueChange = {
                    nickname = it
                    check = NicknameCheck.Ok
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
            HandChoice(hand) { hand = it }
        }

        AppCard {
            SectionTitle(stringResource(R.string.profile_level_title))
            Text(
                stringResource(R.string.profile_level_text),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            StartLevelChoice(level) { level = it }
        }

        Button(
            onClick = { check = onComplete(nickname, hand, level) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.setup_continue)) }

        TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.setup_skip))
        }
    }
}
