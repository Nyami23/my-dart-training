package app.mydart.training.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.mydart.training.R
import app.mydart.training.ui.theme.CardSurface
import app.mydart.training.ui.theme.InputSurface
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
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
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
    Text(
        text = stringResource(R.string.badge_not_implemented, plannedVersion),
        style = MaterialTheme.typography.labelMedium,
        color = Warning,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(InputSurface)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}
