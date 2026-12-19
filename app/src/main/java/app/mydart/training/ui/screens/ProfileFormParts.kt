package app.mydart.training.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.R
import app.mydart.training.data.Hand
import app.mydart.training.data.StartLevel
import app.mydart.training.logic.NicknameCheck
import app.mydart.training.logic.NicknameRules
import app.mydart.training.ui.ChoiceChip

/** Teile, die Ersteinrichtung und Profil gemeinsam nutzen. */

@Composable
fun HandChoice(selected: Hand, onSelect: (Hand) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Hand.entries.forEach { hand ->
            ChoiceChip(hand == selected, stringResource(hand.label())) { onSelect(hand) }
        }
    }
}

@Composable
fun StartLevelChoice(selected: StartLevel, onSelect: (StartLevel) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StartLevel.entries.forEach { level ->
            ChoiceChip(level == selected, stringResource(level.label())) { onSelect(level) }
        }
    }
}

/** Fehlertext zum Namen oder null, wenn alles in Ordnung ist. */
@Composable
fun NicknameCheck.errorText(): String? = when (this) {
    NicknameCheck.Ok -> null
    NicknameCheck.Empty -> stringResource(R.string.error_nickname_empty)
    NicknameCheck.TooLong -> stringResource(R.string.error_nickname_too_long, NicknameRules.MAX_LENGTH)
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

private fun Hand.label(): Int = when (this) {
    Hand.Left -> R.string.hand_left
    Hand.Right -> R.string.hand_right
}

private fun StartLevel.label(): Int = when (this) {
    StartLevel.Beginner -> R.string.level_beginner
    StartLevel.Intermediate -> R.string.level_intermediate
    StartLevel.Experienced -> R.string.level_experienced
}
