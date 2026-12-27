package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/**
 * Stand von B6: geworfene Felder in Wurfreihenfolge, Zielfolge wird aus [seed] je Aufnahme
 * deterministisch neu berechnet (siehe [SwitchTrainingGame.visitTargets]).
 */
data class SwitchTrainingState(
    val seed: Long,
    val plannedDarts: Int,
    val darts: List<DartField> = emptyList(),
) {
    val dartsThrown: Int get() = darts.size

    /** Pro richtigem Segment zählt der Ringwert selbst (S=1, D=2, T=3), nicht der reale Punktwert. */
    val points: Int get() = darts.indices.sumOf { index ->
        val visitIndex = index / SwitchTrainingGame.DARTS_PER_VISIT
        val position = index % SwitchTrainingGame.DARTS_PER_VISIT
        val target = SwitchTrainingGame.visitTargets(seed, visitIndex)[position]
        val dart = darts[index]
        if (dart.segment == target) dart.multiplier else 0
    }
}

/**
 * B6 Switch Training: Ziel wandert zufällig zwischen 1 und 20 (docs/TRAINING_GAMES.md, B6, wie
 * A10 nach D5-Auslegung). Gewertet wird je richtigem Segment der Ringwert selbst (Single 1,
 * Doppel 2, Triple 3), nicht der reale Punktwert.
 *
 * Vorschlag: Die "eigene Auswahl" der Zielzahlen aus der Spezifikation ist in dieser Version noch
 * nicht als Einstellung gebaut, das Ziel kommt immer aus 1 bis 20. Damit entfällt auch der
 * Sonderfall "nur ein verfügbares Ziel", der nur bei einer eingeschränkten Auswahl vorkäme.
 */
class SwitchTrainingGame : TrainingGame<SwitchTrainingState> {
    override val id: String = "B6"
    override val inputKind: InputKind = InputKind.FieldPerDart
    override val resultUnit: String = UNIT_POINTS

    override fun start(settings: GameSettings, random: Random): SwitchTrainingState {
        val seed = settings.extra(GameExtras.SEED_KEY)?.toLongOrNull() ?: random.nextLong()
        val plannedDarts = settings.plannedDarts ?: DEFAULT_PLANNED_DARTS
        return SwitchTrainingState(seed = seed, plannedDarts = plannedDarts)
    }

    override fun targets(state: SwitchTrainingState): List<String> {
        val visitIndex = state.dartsThrown / DARTS_PER_VISIT
        return visitTargets(state.seed, visitIndex).map { it.toString() }
    }

    override fun dartsInNextVisit(state: SwitchTrainingState): Int =
        (state.plannedDarts - state.dartsThrown).coerceAtMost(DARTS_PER_VISIT).coerceAtLeast(0)

    override fun apply(state: SwitchTrainingState, input: VisitInput): GameStep<SwitchTrainingState> {
        require(input is VisitInput.Fields) { "B6 erwartet Felder pro Dart, nicht $input" }
        require(!isFinished(state)) { "Die Übung ist bereits beendet" }
        val thrown = input.values.filterNotNull()
        require(thrown.isNotEmpty()) { "Mindestens ein Dart wird erwartet" }

        val visitIndex = state.dartsThrown / DARTS_PER_VISIT
        val visitTargets = visitTargets(state.seed, visitIndex)
        val targetsLabel = visitTargets.joinToString(",")

        val next = state.copy(darts = state.darts + thrown)
        val recordedDarts = thrown.mapIndexed { position, dart ->
            val target = visitTargets[position]
            RecordedDart(
                position = position,
                category = if (dart.segment == target) HitCategory.Hit else HitCategory.OtherMiss,
                targetSegment = target,
                hitSegment = dart.segment,
                hitMultiplier = dart.multiplier,
            )
        }
        val gained = recordedDarts.sumOf { if (it.category == HitCategory.Hit) it.hitMultiplier!! else 0 }
        val visit = RecordedVisit(
            value = gained,
            dartsThrown = thrown.size,
            dartsCounted = thrown.size,
            targets = targetsLabel,
            darts = recordedDarts,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: SwitchTrainingState): Boolean = state.dartsThrown >= state.plannedDarts

    override fun progress(state: SwitchTrainingState) = GameProgress(
        value = state.points,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedDarts,
    )

    override fun resultValue(state: SwitchTrainingState): Int = state.points

    companion object {
        const val UNIT_POINTS = "points"

        /** Durch 3 teilbar: 33 volle Aufnahmen statt einer unvollständigen letzten. */
        const val DEFAULT_PLANNED_DARTS = 99
        const val DARTS_PER_VISIT = 3
        val TARGET_SEGMENTS: List<Int> = (1..20).toList()
        private const val SWITCH_PERCENT = 33

        /**
         * Zielfolge einer Aufnahme, rein aus (seed, visitIndex) berechnet: Startfeld zufällig,
         * danach je 33 % Wechselchance auf ein anderes freies Feld vor Dart 2 und 3
         * (docs/TRAINING_GAMES.md, D5-Hinweis zur Auslegung von A10, hier auf B6 übertragen).
         */
        fun visitTargets(seed: Long, visitIndex: Int): List<Int> {
            val random = Random(seed xor (visitIndex * 0x9E3779B97F4A7C15UL.toLong()))
            var current = TARGET_SEGMENTS[random.nextInt(TARGET_SEGMENTS.size)]
            val result = mutableListOf(current)
            repeat(DARTS_PER_VISIT - 1) {
                if (random.nextInt(100) < SWITCH_PERCENT) {
                    current = (TARGET_SEGMENTS - current).random(random)
                }
                result += current
            }
            return result
        }
    }
}
