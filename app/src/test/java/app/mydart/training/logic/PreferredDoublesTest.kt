package app.mydart.training.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Bevorzugte Doppel: Speicherform in der Datenbank und Umgang mit defekten Werten. */
class PreferredDoublesTest {

    @Test
    fun `all selectable doubles are D1 to D20 plus bull`() {
        assertEquals(21, PreferredDoubles.all.size)
        assertTrue(PreferredDoubles.BULL in PreferredDoubles.all)
    }

    @Test
    fun `encoding sorts the values so equal selections are stored equally`() {
        assertEquals("8,16,25", PreferredDoubles.encode(setOf(25, 8, 16)))
    }

    @Test
    fun `decoding returns what was encoded`() {
        val selection = setOf(1, 16, 20, PreferredDoubles.BULL)
        assertEquals(selection, PreferredDoubles.decode(PreferredDoubles.encode(selection)))
    }

    @Test
    fun `empty selection round trips`() {
        assertEquals("", PreferredDoubles.encode(emptySet()))
        assertEquals(emptySet<Int>(), PreferredDoubles.decode(""))
    }

    @Test
    fun `invalid values are dropped when encoding`() {
        assertEquals("16", PreferredDoubles.encode(setOf(16, 0, 21, 24)))
    }

    @Test
    fun `broken stored text is cleaned instead of crashing`() {
        assertEquals(setOf(16, 8), PreferredDoubles.decode("16, x,,99,8"))
    }
}
