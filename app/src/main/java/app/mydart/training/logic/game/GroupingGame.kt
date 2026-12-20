package app.mydart.training.logic.game

import app.mydart.training.logic.DartField
import kotlin.random.Random

/** Welche drei Darts einer Aufnahme bei B7 als Gruppe zählen (docs/TRAINING_GAMES.md, B7). */
enum class GroupingVariant {
    /** Alle drei Darts dieselbe Zahl, der Ring ist egal. */
    SameNumber,

    /** Alle drei Darts exakt dieselbe Fläche. */
    SameField,

    /** Der erste Dart legt die Zahl fest, die beiden folgenden müssen sie treffen. */
    FirstSets,
}

/** Stand von B7: Aufnahmen gezählt, erfolgreiche Gruppen gezählt. */
data class GroupingState(
    val variant: GroupingVariant,
    val plannedVisits: Int,
    val visitsPlayed: Int = 0,
    val successCount: Int = 0,
)

/**
 * B7 Grouping: 33 Aufnahmen zu drei Darts, gewertet wird die Anzahl erfüllter Gruppen
 * (docs/TRAINING_GAMES.md, B7). Ein Fehlwurf als erster Dart ergibt nie eine erfolgreiche Gruppe
 * (so als Vorschlag in der Spezifikation benannt), unabhängig von der gewählten Variante.
 *
 * Vorschlag: "Exakt dieselbe Fläche" unterscheidet in dieser Version kleines und großes Single
 * noch nicht, da [DartField] diese beiden Flächen nicht getrennt abbildet. Beide Darts auf
 * irgendeinem Single derselben Zahl gelten als dieselbe Fläche.
 */
class GroupingGame : TrainingGame<GroupingState> {
    override val id: String = "B7"
    override val inputKind: InputKind = InputKind.FieldPerDart
    override val resultUnit: String = UNIT_GROUPS

    override fun start(settings: GameSettings, random: Random) = GroupingState(
        variant = settings.extra(VARIANT_KEY)?.let(::parseVariant) ?: GroupingVariant.SameNumber,
        plannedVisits = settings.plannedVisits ?: DEFAULT_VISITS,
    )

    override fun targets(state: GroupingState): List<String> = emptyList()

    override fun dartsInNextVisit(state: GroupingState): Int = if (isFinished(state)) 0 else DARTS_PER_VISIT

    override fun apply(state: GroupingState, input: VisitInput): GameStep<GroupingState> {
        require(input is VisitInput.Fields) { "B7 erwartet Felder pro Dart, nicht $input" }
        require(!isFinished(state)) { "Die Übung ist bereits beendet" }
        val fields = input.values.filterNotNull()
        require(fields.size == DARTS_PER_VISIT) { "B7 braucht alle drei Darts für eine Gruppe" }

        val success = isSuccessfulGroup(state.variant, fields)
        val next = state.copy(
            visitsPlayed = state.visitsPlayed + 1,
            successCount = state.successCount + if (success) 1 else 0,
        )
        val impliedTarget = fields.first().segment.takeIf { it != 0 }
        val recordedDarts = fields.mapIndexed { position, dart ->
            RecordedDart(
                position = position,
                category = if (dart.segment == impliedTarget) HitCategory.Hit else HitCategory.OtherMiss,
                targetSegment = impliedTarget,
                hitSegment = dart.segment,
                hitMultiplier = dart.multiplier,
            )
        }
        val visit = RecordedVisit(
            value = if (success) 1 else 0,
            dartsThrown = DARTS_PER_VISIT,
            dartsCounted = DARTS_PER_VISIT,
            darts = recordedDarts,
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: GroupingState): Boolean = state.visitsPlayed >= state.plannedVisits

    override fun progress(state: GroupingState) = GameProgress(
        value = state.successCount,
        dartsThrown = state.visitsPlayed * DARTS_PER_VISIT,
        plannedDarts = state.plannedVisits * DARTS_PER_VISIT,
    )

    override fun resultValue(state: GroupingState): Int = state.successCount

    companion object {
        const val UNIT_GROUPS = "groups"
        const val DEFAULT_VISITS = 33
        const val VARIANT_KEY = "variant"
        private const val DARTS_PER_VISIT = 3

        private fun parseVariant(value: String): GroupingVariant? = GroupingVariant.entries.find { it.name == value }

        private fun isSuccessfulGroup(variant: GroupingVariant, fields: List<DartField>): Boolean {
            val first = fields.first()
            if (first.segment == 0) return false
            return when (variant) {
                // Kein Ziel von außen: "dieselbe Zahl" und "der erste Dart legt sie fest" prüfen
                // deshalb dieselbe Bedingung, nur die Lesart unterscheidet sich (docs/TRAINING_GAMES.md, B7).
                GroupingVariant.SameNumber, GroupingVariant.FirstSets ->
                    fields.drop(1).all { it.segment == first.segment }
                GroupingVariant.SameField -> fields.drop(1).all { it == first }
            }
        }
    }
}
