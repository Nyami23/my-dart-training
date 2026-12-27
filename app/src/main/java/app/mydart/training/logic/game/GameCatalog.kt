package app.mydart.training.logic.game

import kotlin.random.Random

/** Fähigkeitsgruppe einer Übung, entspricht den Abschnitten A bis F in docs/TRAINING_GAMES.md. */
enum class SkillGroup { Scoring, Singles, Doubles, Triples, Bull, Checkout }

/**
 * Erzeugt einen Spiellauf, ohne den Zustandstyp der Übung nach außen zu tragen.
 * So kann der Katalog Übungen mit ganz verschiedenen Zuständen in einer Liste führen.
 */
class GameFactory<S : Any>(private val create: () -> TrainingGame<S>) {
    fun start(settings: GameSettings, random: Random): GameRunner<*> =
        GameRunner.start(create(), settings, random)

    fun resume(settings: GameSettings, random: Random, inputs: List<VisitInput>): GameRunner<*> =
        GameRunner.resume(create(), settings, random, inputs)

    val inputKind: InputKind get() = create().inputKind
}

/**
 * Ein Eintrag im Übungskatalog.
 *
 * Der Name bleibt unübersetzt: "100 Darts at 20" oder "Bob's 27" sind im Dart feststehende
 * Bezeichnungen und stehen so in docs/TRAINING_GAMES.md. Übersetzt werden nur die Gruppen und
 * die Erklärungen in der Oberfläche.
 */
data class GameEntry(
    val id: String,
    val name: String,
    val skill: SkillGroup,
    val defaultSettings: GameSettings = GameSettings(),
    /** Null, solange die Übung noch kein Regelmodul hat. */
    val factory: GameFactory<*>? = null,
    /** Ob ein niedrigerer Endwert besser ist, etwa Dartzahl bei A6. Sonst gilt: höher ist besser. */
    val lowerIsBetter: Boolean = false,
) {
    val playable: Boolean get() = factory != null
}

/**
 * Alle Übungen der Kategorien A bis F (47 IDs, docs/TRAINING_GAMES.md).
 *
 * Der Katalog liegt im Code und nicht in der Datenbank: Die IDs sind verbindlich und ändern sich
 * nicht durch Nutzereingaben. Was eine gespielte Einheit tatsächlich verwendet hat, steht als
 * Regelkopie in [app.mydart.training.data.TrainingSession.settings].
 */
object GameCatalog {

    val entries: List<GameEntry> = listOf(
        // A3 und A4 waren bis Version 0.4.2 eigene Einträge mit Ziel 19 bzw. 18, aber dieselbe
        // Regel wie A2 (TargetPracticeGame) und dasselbe freie Zielwahlfeld in der Oberfläche.
        // Issue #9: zu einem Eintrag zusammengelegt, wie bei den analogen Übungen C4, D3 und E1,
        // die auch nur eine ID je Ring haben. Siehe docs/architecture.md, "0.4.3 · Issue #9".
        targetPractice("A2", "99 Darts", 20),
        GameEntry(
            "A5", "Highscore", SkillGroup.Scoring,
            GameSettings(plannedVisits = HighscoreGame.DEFAULT_VISITS),
            factory = GameFactory { HighscoreGame() },
        ),
        GameEntry(
            "A6", "3001 Scoring", SkillGroup.Scoring,
            GameSettings(startRest = X01CountdownGame.DEFAULT_START_REST, finishRule = "DoubleOut"),
            factory = GameFactory { X01CountdownGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "A10", "Scoring Switch", SkillGroup.Scoring,
            GameSettings(plannedDarts = ScoringSwitchGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { ScoringSwitchGame() },
        ),
        GameEntry(
            "A11", "First 9", SkillGroup.Scoring,
            GameSettings(startRest = FirstNineGame.DEFAULT_START_REST, plannedVisits = FirstNineGame.DEFAULT_PLANNED_VISITS, finishRule = "DoubleOut"),
            factory = GameFactory { FirstNineGame() },
        ),
        GameEntry(
            "A12", "Konstanz", SkillGroup.Scoring,
            GameSettings(plannedVisits = ConsistencyGame.DEFAULT_VISITS, target = ConsistencyGame.DEFAULT_TARGET),
            factory = GameFactory { ConsistencyGame() },
        ),

        GameEntry(
            "B1", "Around the Clock", SkillGroup.Singles,
            factory = GameFactory { AroundTheClockGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "B3", "Big Singles", SkillGroup.Singles,
            factory = GameFactory { BigSinglesGame() },
        ),
        GameEntry(
            "B5", "Single Challenge", SkillGroup.Singles,
            GameSettings(target = SingleChallengeGame.DEFAULT_TARGET, plannedDarts = SingleChallengeGame.DEFAULT_DARTS),
            factory = GameFactory { SingleChallengeGame() },
        ),
        GameEntry(
            "B6", "Switch Training", SkillGroup.Singles,
            GameSettings(plannedDarts = SwitchTrainingGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { SwitchTrainingGame() },
        ),
        GameEntry(
            "B7", "Grouping", SkillGroup.Singles,
            GameSettings(plannedVisits = GroupingGame.DEFAULT_VISITS),
            factory = GameFactory { GroupingGame() },
        ),
        GameEntry("B8", "Schwächste Singles", SkillGroup.Singles),
        GameEntry(
            "B9", "Number Master", SkillGroup.Singles,
            factory = GameFactory { NumberMasterGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "B10", "Perfect Round", SkillGroup.Singles,
            GameSettings(timeLimitSeconds = PerfectRoundGame.DEFAULT_TIME_LIMIT_SECONDS),
            factory = GameFactory { PerfectRoundGame() },
        ),

        GameEntry(
            "C1", "Bob's 27", SkillGroup.Doubles,
            factory = GameFactory { BobsTwentySevenGame() },
        ),
        GameEntry(
            "C2", "Around the Clock Doubles", SkillGroup.Doubles,
            factory = GameFactory { AroundTheClockDoublesGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "C4", "99 Darts at Double", SkillGroup.Doubles,
            GameSettings(target = DoublePracticeGame.DEFAULT_TARGET, plannedDarts = DoublePracticeGame.DEFAULT_DARTS),
            factory = GameFactory { DoublePracticeGame() },
        ),
        GameEntry(
            "C5", "Lieblingsdoppel", SkillGroup.Doubles,
            factory = GameFactory { FavouriteDoublesGame() },
        ),
        // C6 wartet auf die 30-Tage-Schwächenauswertung aus Doppel- und Checkouttraining, die erst
        // mit den für 0.6.0 geplanten Schwächenmodulen entsteht (docs/ROADMAP.md). B8 und D6 teilen
        // dieselbe Regel und bleiben deshalb ebenfalls zurückgestellt (siehe GameEntry "B8" oben und
        // "D6" unten).
        GameEntry("C6", "Schwächste Doppel", SkillGroup.Doubles),
        GameEntry(
            "C7", "Doubles Lock", SkillGroup.Doubles,
            factory = GameFactory { DoublesLockGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "C9", "Doppelketten", SkillGroup.Doubles,
            GameSettings(plannedVisits = DoubleChainGame.ROUNDS),
            factory = GameFactory { DoubleChainGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "C10", "3 Darts Doubles", SkillGroup.Doubles,
            factory = GameFactory { DoublesTourGame() },
        ),
        GameEntry(
            "C11", "Double Pressure", SkillGroup.Doubles,
            GameSettings(plannedDarts = DoublePressureGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { DoublePressureGame() },
            lowerIsBetter = true,
        ),

        GameEntry(
            "D1", "Around the Clock Triples", SkillGroup.Triples,
            factory = GameFactory { AroundTheClockTriplesGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "D3", "99 Darts at Triple", SkillGroup.Triples,
            GameSettings(target = TriplePracticeGame.DEFAULT_TARGET, plannedDarts = TriplePracticeGame.DEFAULT_DARTS),
            factory = GameFactory { TriplePracticeGame() },
        ),
        GameEntry(
            "D4", "Power Scoring", SkillGroup.Triples,
            GameSettings(plannedDarts = PowerScoringGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { PowerScoringGame() },
        ),
        GameEntry(
            "D5", "Triple Switch", SkillGroup.Triples,
            GameSettings(plannedDarts = TripleSwitchGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { TripleSwitchGame() },
        ),
        // D6 wartet auf dieselbe 30-Tage-Schwächenauswertung wie B8/C6 (siehe GameEntry "C6" oben).
        GameEntry("D6", "Schwächste Triple", SkillGroup.Triples),
        GameEntry(
            "D7", "Triple Lock", SkillGroup.Triples,
            factory = GameFactory { TripleLockGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "D8", "Triple Challenge", SkillGroup.Triples,
            GameSettings(plannedDarts = TripleChallengeGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { TripleChallengeGame() },
        ),

        GameEntry(
            "E1", "99 Darts at Bull", SkillGroup.Bull,
            GameSettings(plannedDarts = BullPracticeGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { BullPracticeGame() },
        ),
        GameEntry(
            "E4", "Bull Streak", SkillGroup.Bull,
            GameSettings(plannedDarts = BullStreakGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { BullStreakGame() },
        ),
        GameEntry(
            "E5", "Bull Scoring", SkillGroup.Bull,
            GameSettings(plannedDarts = BullScoringGame.DEFAULT_PLANNED_DARTS),
            factory = GameFactory { BullScoringGame() },
        ),
        GameEntry(
            "E6", "Bull Switch", SkillGroup.Bull,
            GameSettings(plannedVisits = BullSwitchGame.DEFAULT_PLANNED_VISITS),
            factory = GameFactory { BullSwitchGame() },
        ),

        GameEntry(
            "F1", "121 Checkout", SkillGroup.Checkout,
            GameSettings(
                startRest = CheckoutPracticeGame.DEFAULT_START_REST,
                plannedDarts = CheckoutPracticeGame.DEFAULT_PLANNED_DARTS,
            ),
            factory = GameFactory { CheckoutPracticeGame() },
        ),
        GameEntry(
            "F2", "170 Checkout", SkillGroup.Checkout,
            GameSettings(
                startRest = CheckoutSprintGame.DEFAULT_START_REST,
                plannedVisits = CheckoutSprintGame.DEFAULT_ROUNDS,
            ),
            factory = GameFactory { CheckoutSprintGame() },
            lowerIsBetter = true,
        ),
        GameEntry(
            "F3", "Catch 40", SkillGroup.Checkout,
            factory = GameFactory { CatchFortyGame() },
        ),
        GameEntry("F4", "2-Dart-Finishes", SkillGroup.Checkout, factory = GameFactory { TwoDartFinishesGame() }),
        GameEntry("F5", "3-Dart-Finishes", SkillGroup.Checkout, factory = GameFactory { ThreeDartFinishesGame() }),
        GameEntry("F8", "Random Checkout", SkillGroup.Checkout, factory = GameFactory { RandomCheckoutGame() }),
        GameEntry("F9", "Checkout Ladder", SkillGroup.Checkout, factory = GameFactory { CheckoutLadderGame() }),
        GameEntry("F11", "Mid Finishes", SkillGroup.Checkout, factory = GameFactory { MidFinishesGame() }),
        GameEntry("F14", "Lieblingsfinishes", SkillGroup.Checkout, factory = GameFactory { FavouriteFinishesGame() }),
        // F15 wartet wie B8/C6/D6 auf die 30-Tage-Schwächenauswertung aus 0.6.0
        // (docs/TRAINING_GAMES.md: "Bei Datenmangel wie C6").
        GameEntry("F15", "Problemfinishes", SkillGroup.Checkout),
        GameEntry("F16", "Setup Training", SkillGroup.Checkout),
        GameEntry("F17", "Checkout-Rechner", SkillGroup.Checkout),
        GameEntry("F18", "Checkout-Quiz", SkillGroup.Checkout),
    )

    private val byId: Map<String, GameEntry> = entries.associateBy { it.id }

    fun find(id: String): GameEntry? = byId[id]

    /** Die Übungen nach Fähigkeit gruppiert, in der Reihenfolge der Spezifikation. */
    fun bySkill(): Map<SkillGroup, List<GameEntry>> = entries.groupBy { it.skill }

    private fun targetPractice(id: String, name: String, target: Int) = GameEntry(
        id = id,
        name = name,
        skill = SkillGroup.Scoring,
        defaultSettings = GameSettings(target = target, plannedDarts = TargetPracticeGame.DEFAULT_DARTS),
        factory = GameFactory { TargetPracticeGame(id, target) },
    )
}
