package app.mydart.training.data

import app.mydart.training.logic.DartField
import app.mydart.training.logic.game.HitCategory
import app.mydart.training.logic.game.InputKind
import app.mydart.training.logic.game.RecordedVisit
import app.mydart.training.logic.game.VisitInput

/** Übersetzt zwischen den Spielregeln und den gespeicherten Zeilen. */
object VisitMapping {

    fun toRow(
        visit: RecordedVisit,
        sessionId: Long,
        position: Int,
        inputKind: InputKind,
    ) = TrainingVisit(
        sessionId = sessionId,
        position = position,
        targets = visit.targets,
        inputKind = inputKind.name,
        dartsThrown = visit.dartsThrown,
        dartsCounted = visit.dartsCounted,
        value = visit.value,
        restBefore = visit.restBefore,
        restAfter = visit.restAfter,
        bust = visit.bust,
        doubleAttempts = visit.doubleAttempts,
    )

    /** Die Dartzeilen einer Aufnahme. Die `visitId` setzt das Repository nach dem Einfügen. */
    fun toDartRows(visit: RecordedVisit): List<VisitDart> = visit.darts.map { dart ->
        VisitDart(
            visitId = 0,
            position = dart.position,
            targetSegment = dart.targetSegment,
            targetMultiplier = dart.targetMultiplier,
            category = dart.category.name,
            hitSegment = dart.hitSegment,
            hitMultiplier = dart.hitMultiplier,
        )
    }

    /**
     * Stellt die ursprüngliche Eingabe einer gespeicherten Aufnahme wieder her, damit eine
     * unterbrochene Einheit nachgerechnet werden kann (docs/ACCEPTANCE_TESTS.md, T16).
     */
    fun toInput(visit: TrainingVisit, darts: List<VisitDart>): VisitInput {
        val ordered = darts.sortedBy { it.position }
        return when (InputKind.valueOf(visit.inputKind)) {
            InputKind.CategoryPerDart ->
                VisitInput.Categories(ordered.map { HitCategory.valueOf(it.category) })

            InputKind.TotalScore ->
                // Ein als Bust gemeldeter Wert lässt sich nicht aus visit_value allein ableiten
                // (der steht dort als 0): das bust-Flag entscheidet, welche Eingabe es war.
                if (visit.bust) VisitInput.Bust(visit.dartsThrown) else VisitInput.Total(visit.value, visit.dartsThrown)

            InputKind.HitCount -> VisitInput.Hits(visit.value, visit.dartsThrown)

            InputKind.FieldPerDart -> VisitInput.Fields(
                ordered.map { dart ->
                    val segment = dart.hitSegment
                    val multiplier = dart.hitMultiplier
                    if (segment == null || multiplier == null) null else DartField(segment, multiplier)
                },
            )
        }
    }
}
