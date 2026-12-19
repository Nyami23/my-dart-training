package app.mydart.training.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Felder der Scheibe: Punkte, Beschriftung, Doppel-Erkennung und Nachbarn im Uhrzeigersinn. */
class DartFieldTest {

    @Test
    fun `fields score segment times ring`() {
        assertEquals(60, DartField.triple(20).points)
        assertEquals(32, DartField.double(16).points)
        assertEquals(5, DartField.single(5).points)
        assertEquals(25, DartField.OUTER_BULL.points)
        assertEquals(50, DartField.BULL.points)
        assertEquals(0, DartField.MISS.points)
    }

    @Test
    fun `bullseye counts as a double but the outer bull does not`() {
        assertTrue(DartField.BULL.isDouble)
        assertFalse(DartField.OUTER_BULL.isDouble)
        assertFalse(DartField.triple(20).isDouble)
    }

    @Test
    fun `labels use the usual dart shorthand`() {
        assertEquals("T20", DartField.triple(20).label)
        assertEquals("D16", DartField.double(16).label)
        assertEquals("S5", DartField.single(5).label)
        assertEquals("25", DartField.OUTER_BULL.label)
        assertEquals("50", DartField.BULL.label)
        assertEquals("Miss", DartField.MISS.label)
    }

    @Test
    fun `fields that do not exist on the board are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { DartField(21, 1) }
        assertThrows(IllegalArgumentException::class.java) { DartField(25, 3) }
        assertThrows(IllegalArgumentException::class.java) { DartField(20, 4) }
        assertThrows(IllegalArgumentException::class.java) { DartField(0, 1) }
    }

    @Test
    fun `the board has 63 possible throws`() {
        // 20 Segmente x 3 Ringe, zwei Bulls und der Fehlwurf.
        assertEquals(63, DartField.ALL.size)
        assertEquals(63, DartField.ALL.toSet().size)
    }

    @Test
    fun `neighbours follow the clockwise board order`() {
        assertEquals(DartBoard.Neighbours(left = 5, right = 1), DartBoard.neighboursOf(20))
        assertEquals(DartBoard.Neighbours(left = 20, right = 18), DartBoard.neighboursOf(1))
        // Das letzte Segment (5) schließt den Kreis wieder an die 20 an.
        assertEquals(DartBoard.Neighbours(left = 12, right = 20), DartBoard.neighboursOf(5))
    }
}
