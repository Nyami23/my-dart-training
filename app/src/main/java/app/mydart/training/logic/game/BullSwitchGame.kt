package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/**
 * Ein Zielfeld einer Bull-Switch-Aufnahme (docs/TRAINING_GAMES.md, E6): eine Zahl (jeder Ring
 * zählt), das Bull (beide Flächen gültig) oder ein fest vorgegebener Ring ohne Zahl (Triple oder
 * Double, jedes Segment zählt – Vorschlag zur Auslegung aus der Spezifikation selbst).
 */
sealed interface BullSwitchTarget {
    val label: String
    fun matches(dart: DartField): Boolean

    data class Number(val segment: Int) : BullSwitchTarget {
        override val label: String = segment.toString()
        override fun matches(dart: DartField): Boolean = dart.segment == segment
    }

    object Bull : BullSwitchTarget {
        override val label: String = "Bull"
        override fun matches(dart: DartField): Boolean = dart.segment == DartField.BULL_SEGMENT
    }

    object TripleAny : BullSwitchTarget {
        override val label: String = "Triple"
        override fun matches(dart: DartField): Boolean = dart.multiplier == 3
    }

    object DoubleAny : BullSwitchTarget {
        override val label: String = "Double"
        override fun matches(dart: DartField): Boolean = dart.multiplier == 2 && dart.segment != DartField.BULL_SEGMENT
    }
}

/** Stand von E6: geworfene Felder in Wurfreihenfolge, Kombination je Aufnahme aus [BullSwitchGame.COMBOS]. */
data class BullSwitchState(
    val plannedVisits: Int,
    val darts: List<DartField> = emptyList(),
) {
    val dartsThrown: Int get() = darts.size
    val visitsPlayed: Int get() = dartsThrown / BullSwitchGame.DARTS_PER_VISIT

    val hits: Int get() = darts.indices.count { index ->
        val visitIndex = index / BullSwitchGame.DARTS_PER_VISIT
        val position = index % BullSwitchGame.DARTS_PER_VISIT
        BullSwitchGame.comboFor(visitIndex)[position].matches(darts[index])
    }
}

/**
 * E6 Bull Switch: 33 Aufnahmen zu drei Darts, alle drei Ziele vorab sichtbar
 * (docs/TRAINING_GAMES.md, E6). Rein statistische Übung, kein Checkout und kein Rest.
 *
 * Vorschlag: Von den neun in der Spezifikation genannten Kombinationen sind sieben fest benannt;
 * diese werden der Reihe nach über alle 33 Aufnahmen wiederholt. "Zufall" und "eigene
 * Kombinationen" brauchen eine eigene Bedienung (Zufallsgenerator bzw. freie Auswahl je Ziel), die
 * noch nicht existiert, und bleiben deshalb ein offener Punkt.
 */
class BullSwitchGame : TrainingGame<BullSwitchState> {
    override val id: String = "E6"
    override val inputKind: InputKind = InputKind.FieldPerDart
    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random) = BullSwitchState(
        plannedVisits = settings.plannedVisits ?: DEFAULT_PLANNED_VISITS,
    )

    override fun targets(state: BullSwitchState): List<String> =
        if (state.visitsPlayed >= state.plannedVisits) emptyList() else comboFor(state.visitsPlayed).map { it.label }

    override fun dartsInNextVisit(state: BullSwitchState): Int =
        if (state.visitsPlayed >= state.plannedVisits) 0 else DARTS_PER_VISIT

    override fun apply(state: BullSwitchState, input: VisitInput): GameStep<BullSwitchState> {
        require(input is VisitInput.Fields) { "E6 erwartet Felder pro Dart, nicht $input" }
        require(!isFinished(state)) { "Die Übung ist bereits beendet" }
        val thrown = input.values.filterNotNull()
        require(thrown.isNotEmpty()) { "Mindestens ein Dart wird erwartet" }

        val combo = comboFor(state.visitsPlayed)
        val next = state.copy(darts = state.darts + thrown)
        val recordedDarts = thrown.mapIndexed { position, dart ->
            val hit = combo[position].matches(dart)
            RecordedDart(
                position = position,
                category = if (hit) HitCategory.Hit else HitCategory.OtherMiss,
                hitSegment = dart.segment,
                hitMultiplier = dart.multiplier,
            )
        }
        val gained = recordedDarts.count { it.category == HitCategory.Hit }
        val visit = RecordedVisit(
            value = gained,
            dartsThrown = thrown.size,
            dartsCounted = thrown.size,
            targets = combo.joinToString(",") { it.label },
            darts = recordedDarts,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: BullSwitchState): Boolean = state.visitsPlayed >= state.plannedVisits

    override fun progress(state: BullSwitchState) = GameProgress(
        value = state.hits,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.plannedVisits * DARTS_PER_VISIT,
    )

    override fun resultValue(state: BullSwitchState): Int = state.hits

    companion object {
        const val UNIT_HITS = "hits"
        const val DEFAULT_PLANNED_VISITS = 33
        const val DARTS_PER_VISIT = 3

        /** Sieben feste Kombinationen aus TRAINING_GAMES.md (E6), zyklisch wiederholt. */
        val COMBOS: List<List<BullSwitchTarget>> = listOf(
            listOf(BullSwitchTarget.Number(20), BullSwitchTarget.Bull, BullSwitchTarget.Number(20)),
            listOf(BullSwitchTarget.Number(19), BullSwitchTarget.Bull, BullSwitchTarget.Number(19)),
            listOf(BullSwitchTarget.Number(18), BullSwitchTarget.Bull, BullSwitchTarget.Number(18)),
            listOf(BullSwitchTarget.Bull, BullSwitchTarget.Number(20), BullSwitchTarget.Bull),
            listOf(BullSwitchTarget.Bull, BullSwitchTarget.Number(19), BullSwitchTarget.Bull),
            listOf(BullSwitchTarget.TripleAny, BullSwitchTarget.TripleAny, BullSwitchTarget.Bull),
            listOf(BullSwitchTarget.TripleAny, BullSwitchTarget.Bull, BullSwitchTarget.DoubleAny),
        )

        fun comboFor(visitIndex: Int): List<BullSwitchTarget> = COMBOS[visitIndex % COMBOS.size]
    }
}
