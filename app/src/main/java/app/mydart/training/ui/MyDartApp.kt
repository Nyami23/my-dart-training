package app.mydart.training.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.mydart.training.data.Profile
import app.mydart.training.ui.screens.SetupScreen
import app.mydart.training.AppSection
import app.mydart.training.R
import app.mydart.training.ui.screens.GameSessionScreen
import app.mydart.training.ui.screens.HomeScreen
import app.mydart.training.ui.screens.PlaceholderScreen
import app.mydart.training.ui.screens.ProfileScreen
import app.mydart.training.ui.screens.TestVisitScreen
import app.mydart.training.ui.screens.TrainingScreen
import app.mydart.training.ui.theme.Accent
import app.mydart.training.ui.theme.CardSurface
import app.mydart.training.ui.theme.InputSurface
import app.mydart.training.ui.theme.TextSecondary

/** Breite, ab der Inhalte auf Tablets mittig begrenzt werden, damit Text lesbar bleibt. */
private val MaxContentWidth = 720.dp

/** Wurzel der App: untere Navigation mit fünf Bereichen und der jeweils gewählte Inhalt. */
@Composable
fun MyDartApp(viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Surface setzt die Textfarbe für alles darunter. Ohne sie wäre Text in der Ersteinrichtung
    // (die außerhalb des Scaffolds liegt) schwarz auf dunklem Grund.
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        AppContent(state, viewModel)
    }
}

@Composable
private fun AppContent(state: ProfileUiState, viewModel: ProfileViewModel) {
    when (val current = state) {
        // Kurzer Moment beim Start, in dem die Datenbank gelesen wird: nichts zeigen statt Flackern.
        ProfileUiState.Loading -> Box(Modifier.fillMaxSize())
        ProfileUiState.NeedsSetup -> Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(modifier = Modifier.widthIn(max = MaxContentWidth)) {
                SetupScreen(onComplete = viewModel::completeSetup, onSkip = viewModel::skipSetup)
            }
        }
        is ProfileUiState.Ready -> MainContent(current.profile, viewModel)
    }
}

@Composable
private fun MainContent(profile: Profile, viewModel: ProfileViewModel) {
    // rememberSaveable: Bereich bleibt bei Drehen, Größenänderung und Sprachwechsel erhalten.
    var selected by rememberSaveable { mutableStateOf(AppSection.Start) }
    var showTestVisit by rememberSaveable { mutableStateOf(false) }

    // Hier und nicht im Trainingsbildschirm selbst gehalten: Der wird beim Öffnen einer Übung aus
    // der Komposition entfernt und beim Zurückgehen neu aufgebaut, ein dort erzeugter Scroll-Status
    // ginge also jedes Mal verloren. So bleibt die Position erhalten.
    val trainingScrollState = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }

    val catalogViewModel: TrainingCatalogViewModel = viewModel(factory = TrainingCatalogViewModel.Factory)
    val catalog by catalogViewModel.state.collectAsStateWithLifecycle()
    val sessionViewModel: TrainingSessionViewModel = viewModel(factory = TrainingSessionViewModel.Factory)
    val session by sessionViewModel.state.collectAsStateWithLifecycle()

    // Eine Übung von der Startseite aus öffnen wechselt mit in den Trainingsbereich.
    val openGame: (String) -> Unit = { gameId ->
        sessionViewModel.open(gameId)
        showTestVisit = false
        selected = AppSection.Training
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = CardSurface) {
                AppSection.entries.forEach { section ->
                    NavigationBarItem(
                        selected = section == selected,
                        onClick = {
                            selected = section
                            // Ein Wechsel in einen anderen Bereich schließt die Testaufnahme.
                            // Eine laufende Einheit bleibt offen: Sie wird gespeichert, und der
                            // Trainingsbereich zeigt sie beim Zurückkommen unverändert.
                            showTestVisit = false
                        },
                        icon = { Icon(section.icon(), contentDescription = null) },
                        // Text immer sichtbar: Bedeutung nicht nur über das Symbol (docs/UI_UX.md).
                        label = { Text(stringResource(section.titleRes)) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            indicatorColor = InputSurface,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(modifier = Modifier.widthIn(max = MaxContentWidth)) {
                when (selected) {
                    AppSection.Start -> HomeScreen(
                        nickname = profile.nickname,
                        state = catalog,
                        onOpenTraining = { selected = AppSection.Training },
                        onOpenGame = openGame,
                    )
                    AppSection.Training -> {
                        val current = session
                        when {
                            showTestVisit ->
                                TestVisitScreen(layoutHand = profile.layoutHand, onBack = { showTestVisit = false })
                            current != null -> GameSessionScreen(
                                state = current,
                                viewModel = sessionViewModel,
                                onClose = sessionViewModel::close,
                            )
                            else -> TrainingScreen(
                                state = catalog,
                                onOpenGame = openGame,
                                onResume = sessionViewModel::resumeSession,
                                onEndRunning = catalogViewModel::endRunning,
                                onToggleFavorite = catalogViewModel::toggleFavorite,
                                onOpenTestVisit = { showTestVisit = true },
                                scrollState = trainingScrollState,
                            )
                        }
                    }
                    AppSection.Match -> PlaceholderScreen(
                        title = R.string.nav_match,
                        description = R.string.placeholder_match,
                        plannedVersion = "0.9.0",
                    )
                    AppSection.Statistics -> PlaceholderScreen(
                        title = R.string.nav_statistics,
                        description = R.string.placeholder_statistics,
                        plannedVersion = "0.7.0",
                    )
                    AppSection.Profile -> ProfileScreen(profile, viewModel)
                }
            }
        }
    }
}

// Vorläufige Symbole aus dem Standardsatz von Material. Eigene Symbole folgen mit dem Logo.
private fun AppSection.icon(): ImageVector = when (this) {
    AppSection.Start -> Icons.Filled.Home
    AppSection.Training -> Icons.Filled.PlayArrow
    AppSection.Match -> Icons.Filled.Star
    AppSection.Statistics -> Icons.AutoMirrored.Filled.List
    AppSection.Profile -> Icons.Filled.Person
}
