package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von E4: aktuelle und längste Serie, verbleibende Leben. */
data class BullStreakState(
    val plannedDarts: Int,
    val lives: Int = BullStreakGame.DEFAULT_LIVES,
    val dartsThrown: Int = 0,
    val streak: Int = 0,
    val longestStreak: Int = 0,
) {
    val finished: Boolean get() = lives <= 0 || dartsThrown >= plannedDarts
}

/**
 * E4 Bull Streak: 60 Darts, zehn Leben, 25 und 50 verlängern die Serie gleichwertig
 * (docs/TRAINING_GAMES.md, E4). Jeder Fehlwurf kostet ein Leben und setzt die aktuelle Serie auf
 * null zurück; bei null Leben endet die Übung sofort, weitere in derselben Aufnahme bereits
 * eingegebene Darts werden nicht mehr gezählt (wie bei einem Bust in den X01-Übungen).
 *
 * Vorschlag: Die Spezifikation nennt "zehn einstellbare Leben"; eine Bedienung dafür existiert
 * noch nicht. Fester Standardwert zehn, wie bei anderen noch nicht einstellbaren Werten.
 */
class BullStreakGame : TrainingGame<BullStreakState> {
    override val id: String = "E4"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_STREAK

    override fun start(settings: GameSettings, random: Random) = BullStreakState(
        plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS,
    )

    override fun targets(state: BullStreakState): List<String> = listOf(TARGET_LABEL)

    override fun categoryOptions(state: BullStreakState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: BullStreakState): Int =
        if (state.finished) 0 else (state.plannedDarts - state.dartsThrown).coerceIn(0, DARTS_PER_VISIT)

    override fun apply(state: BullStreakState, input: VisitInput): GameStep<BullStreakState> {
        require(input is VisitInput.Categories) { "E4 erwartet eine Einordnung je Dart, nicht $input" }
        val expected = dartsInNextVisit(state)
        require(expected > 0) { "Die Übung ist bereits beendet" }
        require(input.values.size == expected) {
            "Diese Aufnahme hat $expected Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        var lives = state.lives
        var streak = state.streak
        var longest = state.longestStreak
        val darts = mutableListOf<RecordedDart>()
        for (category in input.values) {
            darts.add(RecordedDart(position = darts.size, category = category))
            if (category == HitCategory.Hit) {
                streak++
                longest = maxOf(longest, streak)
            } else {
                streak = 0
                lives--
            }
            // Folgewürfe nach Spielende ignorieren (docs/TRAINING_GAMES.md, E4).
            if (lives <= 0) break
        }
        val next = state.copy(
            dartsThrown = state.dartsThrown + darts.size,
            lives = lives,
            streak = streak,
            longestStreak = longest,
        )
        val visit = RecordedVisit(
            value = darts.count { it.category == HitCategory.Hit },
            dartsThrown = input.values.size,
            dartsCounted = darts.size,
            targets = TARGET_LABEL,
            darts = darts,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: BullStreakState): Boolean = state.finished

    override fun progress(state: BullStreakState) = GameProgress(
        value = state.longestStreak,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
        extra = "Lives ${state.lives}, streak ${state.streak}",
    )

    override fun resultValue(state: BullStreakState): Int = state.longestStreak

    companion object {
        const val UNIT_STREAK = "streak"
        const val DEFAULT_PLANNED_DARTS = 60
        const val DEFAULT_LIVES = 10
        private const val DARTS_PER_VISIT = 3
        const val TARGET_LABEL = "Bull"

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)
    }
}
