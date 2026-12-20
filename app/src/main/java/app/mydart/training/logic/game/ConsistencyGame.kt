package app.mydart.training.logic.game

import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import kotlin.random.Random

/**
 * Stand von A12: kein Rest, nur ein wanderndes Ziel, das nach Erfolgsserien steigt und nach
 * Fehlschlägen sinkt (docs/TRAINING_GAMES.md, A12).
 */
data class ConsistencyState(
    val plannedVisits: Int,
    val target: Int,
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val visitsPlayed: Int = 0,
)

/**
 * A12 Konstanz: Jede Aufnahme muss mindestens das aktuelle Ziel erreichen. Nach fünf Erfolgen in
 * Folge steigt das Ziel um 5 (gedeckelt bei [ConsistencyGame.CAP]), nach einem Fehlschlag sinkt es
 * um 5 (mindestens [ConsistencyGame.FLOOR]) und die Serie bricht ab. Gewertet wird die längste
 * erreichte Serie, nicht die Summe (docs/TRAINING_GAMES.md, A12).
 */
class ConsistencyGame : TrainingGame<ConsistencyState> {
    override val id: String = "A12"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_STREAK

    override fun start(settings: GameSettings, random: Random): ConsistencyState {
        val plannedVisits = settings.plannedVisits ?: DEFAULT_VISITS
        val target = settings.target ?: DEFAULT_TARGET
        return ConsistencyState(plannedVisits = plannedVisits, target = target)
    }

    override fun targets(state: ConsistencyState): List<String> = listOf(state.target.toString())

    override fun dartsInNextVisit(state: ConsistencyState): Int =
        if (isFinished(state)) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: ConsistencyState, total: Int): RejectReason? =
        if (ScoreRules.isPossibleTotal(total, ScoreRules.DARTS_PER_VISIT)) null else RejectReason.NotReachable

    override fun apply(state: ConsistencyState, input: VisitInput): GameStep<ConsistencyState> {
        require(input is VisitInput.Total) { "A12 erwartet einen Gesamtscore, nicht $input" }
        require(!isFinished(state)) { "Die Übung ist bereits beendet" }
        require(validateTotal(state, input.score) == null) { "Ungültiger Score: ${input.score}" }

        val success = input.score >= state.target
        val streak = if (success) state.streak + 1 else 0
        val target = when {
            success && streak % STREAK_FOR_STEP_UP == 0 -> (state.target + STEP).coerceAtMost(CAP)
            !success -> (state.target - STEP).coerceAtLeast(FLOOR)
            else -> state.target
        }
        val next = state.copy(
            target = target,
            streak = streak,
            longestStreak = maxOf(state.longestStreak, streak),
            visitsPlayed = state.visitsPlayed + 1,
        )
        val visit = RecordedVisit(
            value = input.score,
            dartsThrown = ScoreRules.DARTS_PER_VISIT,
            dartsCounted = ScoreRules.DARTS_PER_VISIT,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: ConsistencyState): Boolean = state.visitsPlayed >= state.plannedVisits

    override fun progress(state: ConsistencyState) = GameProgress(
        value = state.longestStreak,
        dartsThrown = state.visitsPlayed * ScoreRules.DARTS_PER_VISIT,
        plannedDarts = state.plannedVisits * ScoreRules.DARTS_PER_VISIT,
        extra = "Target ${state.target}, streak ${state.streak}",
    )

    override fun resultValue(state: ConsistencyState): Int = state.longestStreak

    companion object {
        const val UNIT_STREAK = "streak"
        const val DEFAULT_VISITS = 30
        const val DEFAULT_TARGET = 60
        const val STEP = 5
        const val STREAK_FOR_STEP_UP = 5
        const val CAP = 180
        const val FLOOR = 40
    }
}
