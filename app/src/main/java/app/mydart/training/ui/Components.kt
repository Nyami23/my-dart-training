package app.mydart.training.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.R
import app.mydart.training.ui.theme.Accent
import app.mydart.training.ui.theme.Background
import app.mydart.training.ui.theme.CardSurface
import app.mydart.training.ui.theme.InputSurface
import app.mydart.training.ui.theme.TextSecondary
import app.mydart.training.ui.theme.Warning

/** Abgerundete Karte im Stil von docs/UI_UX.md. Inhalt wird untereinander angeordnet. */
@Composable
fun AppCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

/**
 * Kennzeichnet einen Bereich, den es in dieser Version noch nicht gibt.
 * Text statt nur Farbe, damit die Bedeutung ohne Farbwahrnehmung klar bleibt.
 */
@Composable
fun NotImplementedBadge(plannedVersion: String, modifier: Modifier = Modifier) {
    BadgeText(stringResource(R.string.badge_not_implemented, plannedVersion), modifier)
}

/** Für Einstellungen, die schon gespeichert werden, aber erst mit späteren Funktionen wirken. */
@Composable
fun EffectLaterBadge(modifier: Modifier = Modifier) {
    BadgeText(stringResource(R.string.badge_effect_later), modifier)
}

@Composable
private fun BadgeText(text: String, modifier: Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = Warning,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(InputSurface)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

/** Auswahl-Chip in der Akzentfarbe (der Material-Standard wäre lila-grau und passt nicht zum Design). */
@Composable
fun ChoiceChip(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Accent,
            selectedLabelColor = Background,
        ),
    )
}

/** Eine Einstellung mit Titel, kurzer Erklärung und Schalter. */
@Composable
fun SwitchRow(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
