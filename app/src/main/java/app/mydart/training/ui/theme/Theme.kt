package app.mydart.training.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Bewusst nur ein dunkles Schema und keine dynamischen Systemfarben:
// docs/UI_UX.md verlangt ein festes, ausschließlich dunkles Erscheinungsbild.
private val AppColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Background,
    secondary = Accent,
    onSecondary = Background,
    background = Background,
    onBackground = TextPrimary,
    surface = Background,
    onSurface = TextPrimary,
    surfaceVariant = InputSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = InputSurface,
    error = Negative,
    outline = TextSecondary,
    outlineVariant = InputSurface,
)

@Composable
fun MyDartTrainingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content,
    )
}
