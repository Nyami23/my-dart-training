package app.mydart.training.logic.game

import app.mydart.training.logic.RejectReason
import app.mydart.training.logic.ScoreRules
import kotlin.random.Random

/** Stand von A5 Highscore: nur die bisher eingegebenen Summen zählen, es gibt keinen Rest. */
data class HighscoreState(
    val plannedVisits: Int,
    val scores: List<Int> = emptyList(),
) {
    val sum: Int get() = scores.sum()
}

/**
 * A5 Highscore: 33 Aufnahmen Gesamtscore, höchste Summe gewinnt (docs/TRAINING_GAMES.md, A5).
 *
 * Reine Punktsammlung ohne Rest und ohne Bust: Jede gültige Dreidartsumme (0–180, aber nicht jede
 * Zahl dazwischen, docs/ACCEPTANCE_TESTS.md T03) wird einfach addiert.
 */
class HighscoreGame : TrainingGame<HighscoreState> {
    override val id: String = "A5"
    override val inputKind: InputKind = InputKind.TotalScore
    override val resultUnit: String = UNIT_POINTS

    override fun start(settings: GameSettings, random: Random) =
        HighscoreState(plannedVisits = settings.plannedVisits ?: DEFAULT_VISITS)

    override fun targets(state: HighscoreState): List<String> = emptyList()

    override fun dartsInNextVisit(state: HighscoreState): Int =
        if (isFinished(state)) 0 else ScoreRules.DARTS_PER_VISIT

    override fun validateTotal(state: HighscoreState, total: Int): RejectReason? =
        if (ScoreRules.isPossibleTotal(total, ScoreRules.DARTS_PER_VISIT)) null else RejectReason.NotReachable

    override fun apply(state: HighscoreState, input: VisitInput): GameStep<HighscoreState> {
        require(input is VisitInput.Total) { "A5 erwartet einen Gesamtscore, nicht $input" }
        require(!isFinished(state)) { "Die Übung ist bereits beendet" }
        require(validateTotal(state, input.score) == null) { "Ungültiger Score: ${input.score}" }

        val next = state.copy(scores = state.scores + input.score)
        val visit = RecordedVisit(
            value = input.score,
            dartsThrown = ScoreRules.DARTS_PER_VISIT,
            dartsCounted = ScoreRules.DARTS_PER_VISIT,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: HighscoreState): Boolean = state.scores.size >= state.plannedVisits

    override fun progress(state: HighscoreState) = GameProgress(
        value = state.sum,
        dartsThrown = state.scores.size * ScoreRules.DARTS_PER_VISIT,
        plannedDarts = state.plannedVisits * ScoreRules.DARTS_PER_VISIT,
    )

    override fun resultValue(state: HighscoreState): Int = state.sum

    companion object {
        const val UNIT_POINTS = "points"
        const val DEFAULT_VISITS = 33
    }
}
