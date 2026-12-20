package app.mydart.training.logic.game

import kotlin.random.Random

/**
 * Stand von B10: drei zufällige Ziele je Runde, aus [seed] und [roundIndex] deterministisch
 * berechnet (siehe [PerfectRoundGame.roundTargets]). [roundIndex] steigt nur bei Erfolg, bei
 * Fehlschlag bleibt dieselbe Kombination bestehen.
 */
data class PerfectRoundState(
    val seed: Long,
    val roundIndex: Int = 0,
    val dartsThrown: Int = 0,
    val perfectCount: Int = 0,
)

/**
 * B10 Perfect Round: drei zufällige Ziele in exakter Reihenfolge treffen, bei Erfolg eine neue
 * Kombination, bei Fehler dieselbe noch einmal (docs/TRAINING_GAMES.md, B10). Gewertet wird die
 * Zahl perfekter Aufnahmen.
 *
 * Das Zeitlimit von 15 Minuten ([GameSettings.timeLimitSeconds]) liegt außerhalb dieses
 * Regelmoduls: [isFinished] meldet hier nie "fertig", das Beenden nach Ablauf der Zeit übernimmt
 * [app.mydart.training.ui.TrainingSessionViewModel] anhand der gespielten Zeit (docs/architecture.md).
 */
class PerfectRoundGame : TrainingGame<PerfectRoundState> {
    override val id: String = "B10"
    override val inputKind: InputKind = InputKind.CategoryPerDart
    override val resultUnit: String = UNIT_ROUNDS

    override fun start(settings: GameSettings, random: Random): PerfectRoundState {
        val seed = settings.extra(GameExtras.SEED_KEY)?.toLongOrNull() ?: random.nextLong()
        return PerfectRoundState(seed = seed)
    }

    override fun targets(state: PerfectRoundState): List<String> =
        roundTargets(state.seed, state.roundIndex).map { it.toString() }

    override fun categoryOptions(state: PerfectRoundState): List<HitCategory> = CATEGORIES

    override fun dartsInNextVisit(state: PerfectRoundState): Int = DARTS_PER_VISIT

    override fun apply(state: PerfectRoundState, input: VisitInput): GameStep<PerfectRoundState> {
        require(input is VisitInput.Categories) { "B10 erwartet eine Einordnung je Dart, nicht $input" }
        require(input.values.size == DARTS_PER_VISIT) {
            "Diese Aufnahme hat $DARTS_PER_VISIT Darts, eingegeben wurden ${input.values.size}"
        }
        require(input.values.all { it in CATEGORIES }) { "Einordnung passt nicht zu dieser Übung" }

        val targets = roundTargets(state.seed, state.roundIndex)
        val perfect = input.values.all { it == HitCategory.Hit }
        val next = state.copy(
            roundIndex = if (perfect) state.roundIndex + 1 else state.roundIndex,
            dartsThrown = state.dartsThrown + DARTS_PER_VISIT,
            perfectCount = state.perfectCount + if (perfect) 1 else 0,
        )
        val visit = RecordedVisit(
            value = if (perfect) 1 else 0,
            dartsThrown = DARTS_PER_VISIT,
            dartsCounted = DARTS_PER_VISIT,
            targets = targets.joinToString(","),
            darts = input.values.mapIndexed { index, category ->
                RecordedDart(position = index, category = category, targetSegment = targets[index])
            },
        )
        return GameStep(next, visit)
    }

    /** Endet nie von sich aus: das Zeitlimit prüft die Oberfläche (siehe Klassen-KDoc). */
    override fun isFinished(state: PerfectRoundState): Boolean = false

    override fun progress(state: PerfectRoundState) = GameProgress(
        value = state.perfectCount,
        dartsThrown = state.dartsThrown,
    )

    override fun resultValue(state: PerfectRoundState): Int = state.perfectCount

    companion object {
        const val UNIT_ROUNDS = "rounds"
        const val DEFAULT_TIME_LIMIT_SECONDS = 900
        private const val DARTS_PER_VISIT = 3

        private val CATEGORIES = listOf(HitCategory.Hit, HitCategory.OtherMiss)

        /** Drei verschiedene Zahlen 1 bis 20, rein aus (seed, roundIndex) berechnet. */
        fun roundTargets(seed: Long, roundIndex: Int): List<Int> {
            val random = Random(seed xor (roundIndex * 0x9E3779B97F4A7C15UL.toLong()))
            return (1..20).shuffled(random).take(DARTS_PER_VISIT)
        }
    }
}
