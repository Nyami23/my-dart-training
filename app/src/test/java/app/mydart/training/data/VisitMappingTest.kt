package app.mydart.training.data

import app.mydart.training.logic.DartField
import app.mydart.training.logic.game.HitCategory
import app.mydart.training.logic.game.InputKind
import app.mydart.training.logic.game.RecordedDart
import app.mydart.training.logic.game.RecordedVisit
import app.mydart.training.logic.game.VisitInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Übersetzung zwischen Spielregeln und gespeicherten Zeilen (Grundlage für T16). */
class VisitMappingTest {

    private val visit = RecordedVisit(
        value = 2,
        dartsThrown = 3,
        dartsCounted = 3,
        targets = "20",
        darts = listOf(
            RecordedDart(0, HitCategory.Hit, targetSegment = 20),
            RecordedDart(1, HitCategory.LeftNeighbour, targetSegment = 20),
            RecordedDart(2, HitCategory.Hit, targetSegment = 20),
        ),
    )

    @Test
    fun `a visit keeps its values in the row`() {
        val row = VisitMapping.toRow(visit, sessionId = 7, position = 2, inputKind = InputKind.CategoryPerDart)
        assertEquals(7, row.sessionId)
        assertEquals(2, row.position)
        assertEquals("20", row.targets)
        assertEquals("CategoryPerDart", row.inputKind)
        assertEquals(2, row.value)
        assertEquals(3, row.dartsThrown)
    }

    @Test
    fun `categories survive the round trip through the database rows`() {
        val row = VisitMapping.toRow(visit, 1, 0, InputKind.CategoryPerDart)
        val darts = VisitMapping.toDartRows(visit)
        val input = VisitMapping.toInput(row, darts)

        assertEquals(
            VisitInput.Categories(listOf(HitCategory.Hit, HitCategory.LeftNeighbour, HitCategory.Hit)),
            input,
        )
    }

    @Test
    fun `darts out of order are sorted back into throwing order`() {
        val row = VisitMapping.toRow(visit, 1, 0, InputKind.CategoryPerDart)
        val shuffled = VisitMapping.toDartRows(visit).reversed()
        val input = VisitMapping.toInput(row, shuffled) as VisitInput.Categories

        assertEquals(listOf(HitCategory.Hit, HitCategory.LeftNeighbour, HitCategory.Hit), input.values)
    }

    @Test
    fun `a total score keeps no single darts`() {
        val row = VisitMapping.toRow(
            RecordedVisit(value = 60, dartsThrown = 3, dartsCounted = 3),
            sessionId = 1,
            position = 0,
            inputKind = InputKind.TotalScore,
        )
        assertEquals(VisitInput.Total(60, 3), VisitMapping.toInput(row, emptyList()))
    }

    @Test
    fun `a bust comes back as a bust, not as a zero total`() {
        val row = VisitMapping.toRow(
            RecordedVisit(value = 0, dartsThrown = 2, dartsCounted = 2, bust = true),
            sessionId = 1,
            position = 0,
            inputKind = InputKind.TotalScore,
        )
        assertEquals(VisitInput.Bust(2), VisitMapping.toInput(row, emptyList()))
    }

    @Test
    fun `known fields come back as fields`() {
        val recorded = RecordedVisit(
            value = 60,
            dartsThrown = 2,
            dartsCounted = 2,
            darts = listOf(
                RecordedDart(0, HitCategory.Hit, hitSegment = 20, hitMultiplier = 3),
                // Nicht erfasstes Feld: Der Dart bleibt leer statt erfunden zu werden.
                RecordedDart(1, HitCategory.OtherMiss),
            ),
        )
        val row = VisitMapping.toRow(recorded, 1, 0, InputKind.FieldPerDart)
        val input = VisitMapping.toInput(row, VisitMapping.toDartRows(recorded)) as VisitInput.Fields

        assertEquals(DartField.triple(20), input.values[0])
        assertTrue(input.values[1] == null)
    }
}
