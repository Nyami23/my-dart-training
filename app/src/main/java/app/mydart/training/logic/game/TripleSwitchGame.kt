package app.mydart.training.logic.game

import kotlin.random.Random

/**
 * Stand von D5: geworfene Felder in Wurfreihenfolge, Zielfolge wird wie bei A10 aus [seed] je
 * Aufnahme deterministisch neu berechnet (siehe [ScoringSwitchGame.visitTargets]).
 */
data class TripleSwitchState(
    val seed: Long,
    val plannedDarts: Int,
    val darts: List<app.mydart.training.logic.DartField> = emptyList(),
) {
    val dartsThrown: Int get() = darts.size

    val points: Int get() = darts.indices.count { index ->
        val visitIndex = index / TripleSwitchGame.DARTS_PER_VISIT
        val position = index % TripleSwitchGame.DARTS_PER_VISIT
        val target = ScoringSwitchGame.visitTargets(seed, visitIndex)[position]
        val dart = darts[index]
        dart.segment == target && dart.multiplier == 3
    }
}

/**
 * D5 Triple Switch: Ziel wandert zufällig zwischen 20, 19 und 18, 33 % Wechselchance vor dem
 * zweiten und dritten Dart (docs/TRAINING_GAMES.md, D5 – dieselbe Auslegung wie bei A10, deshalb
 * wird [ScoringSwitchGame.visitTargets] direkt wiederverwendet statt die Zielfolge ein zweites Mal
 * zu berechnen). Anders als bei A10 zählt hier nur ein echter Tripletreffer auf dem vorgegebenen
 * Ziel einen Punkt, nicht der reale Feldwert.
 *
 * Die Zielfolge einer Aufnahme kommt rein aus `(seed, visitIndex)`, nicht aus einem mitgeführten
 * [Random]: So bleibt sie bei Rücknahme oder Fortsetzen exakt gleich (docs/TRAINING_GAMES.md, D5).
 *
 * Vorschlag: Die Spezifikation nennt keine Dartzahl für diese Übung; 99 Darts passt zum Muster
 * von A10 (derselben Zielmechanik) und ist durch 3 teilbar.
 */
class TripleSwitchGame : TrainingGame<TripleSwitchState> {
    override val id: String = "D5"
    override val inputKind: InputKind = InputKind.FieldPerDart
    override val resultUnit: String = UNIT_POINTS

    override fun start(settings: GameSettings, random: Random): TripleSwitchState {
        val seed = settings.extra(GameExtras.SEED_KEY)?.toLongOrNull() ?: random.nextLong()
        val plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS
        return TripleSwitchState(seed = seed, plannedDarts = plannedDarts)
    }

    override fun targets(state: TripleSwitchState): List<String> {
        val visitIndex = state.dartsThrown / DARTS_PER_VISIT
        return ScoringSwitchGame.visitTargets(state.seed, visitIndex).map { "T$it" }
    }

    override fun dartsInNextVisit(state: TripleSwitchState): Int =
        (state.plannedDarts - state.dartsThrown).coerceAtMost(DARTS_PER_VISIT).coerceAtLeast(0)

    override fun apply(state: TripleSwitchState, input: VisitInput): GameStep<TripleSwitchState> {
        require(input is VisitInput.Fields) { "D5 erwartet Felder pro Dart, nicht $input" }
        require(!isFinished(state)) { "Die Übung ist bereits beendet" }
        val thrown = input.values.filterNotNull()
        require(thrown.isNotEmpty()) { "Mindestens ein Dart wird erwartet" }

        val visitIndex = state.dartsThrown / DARTS_PER_VISIT
        val visitTargets = ScoringSwitchGame.visitTargets(state.seed, visitIndex)
        val targetsLabel = visitTargets.joinToString(",")

        val next = state.copy(darts = state.darts + thrown)
        val recordedDarts = thrown.mapIndexed { position, dart ->
            val target = visitTargets[position]
            val hit = dart.segment == target && dart.multiplier == 3
            RecordedDart(
                position = position,
                category = if (hit) HitCategory.Hit else HitCategory.OtherMiss,
                targetSegment = target,
                targetMultiplier = 3,
                hitSegment = dart.segment,
                hitMultiplier = dart.multiplier,
            )
        }
        val gained = recordedDarts.count { it.category == HitCategory.Hit }
        val visit = RecordedVisit(
            value = gained,
            dartsThrown = thrown.size,
            dartsCounted = thrown.size,
            targets = targetsLabel,
            darts = recordedDarts,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: TripleSwitchState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: TripleSwitchState) = GameProgress(
        value = state.points,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: TripleSwitchState): Int = state.points

    companion object {
        const val UNIT_POINTS = "points"
        const val DEFAULT_PLANNED_DARTS = 99
        const val DARTS_PER_VISIT = 3
    }
}
