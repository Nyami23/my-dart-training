package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Der Katalog der Kategorien A bis F (docs/TRAINING_GAMES.md, docs/ACCEPTANCE_TESTS.md T24). */
class GameCatalogTest {

    @Test
    fun `the catalog holds the 47 exercises of categories A to F`() {
        // A3 und A4 sind seit Issue #9 in A2 aufgegangen (siehe GameCatalog.kt).
        assertEquals(47, GameCatalog.entries.size)
    }

    @Test
    fun `every game id appears exactly once`() {
        val ids = GameCatalog.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `every id starts with the letter of its skill group`() {
        val letters = mapOf(
            SkillGroup.Scoring to 'A',
            SkillGroup.Singles to 'B',
            SkillGroup.Doubles to 'C',
            SkillGroup.Triples to 'D',
            SkillGroup.Bull to 'E',
            SkillGroup.Checkout to 'F',
        )
        GameCatalog.entries.forEach { entry ->
            assertEquals("Falsche Gruppe für ${entry.id}", letters[entry.skill], entry.id.first())
        }
    }

    @Test
    fun `A2 is playable with a free target and 100 darts`() {
        val entry = GameCatalog.find("A2")
        assertNotNull("A2 fehlt im Katalog", entry)
        assertTrue("A2 ist nicht spielbar", entry!!.playable)
        assertEquals(20, entry.defaultSettings.target)
        assertEquals(100, entry.defaultSettings.plannedDarts)
        assertEquals(InputKind.CategoryPerDart, entry.factory!!.inputKind)
    }

    @Test
    fun `A3 and A4 no longer exist as separate entries`() {
        assertNull(GameCatalog.find("A3"))
        assertNull(GameCatalog.find("A4"))
    }

    @Test
    fun `A5, A6, A10, A11 and A12 are playable`() {
        listOf("A5", "A6", "A10", "A11", "A12").forEach { id ->
            val entry = GameCatalog.find(id)
            assertNotNull("$id fehlt im Katalog", entry)
            assertTrue("$id ist nicht spielbar", entry!!.playable)
        }
    }

    @Test
    fun `A6 scores fewer darts as the better result`() {
        assertTrue(GameCatalog.find("A6")!!.lowerIsBetter)
    }

    @Test
    fun `B1, B3, B5, B6, B7, B9 and B10 are playable, B8 waits for C6`() {
        listOf("B1", "B3", "B5", "B6", "B7", "B9", "B10").forEach { id ->
            val entry = GameCatalog.find(id)
            assertNotNull("$id fehlt im Katalog", entry)
            assertTrue("$id ist nicht spielbar", entry!!.playable)
        }
        assertTrue("B8 sollte noch nicht spielbar sein", GameCatalog.find("B8")?.playable == false)
    }

    @Test
    fun `B1 and B9 score fewer darts as the better result`() {
        assertTrue(GameCatalog.find("B1")!!.lowerIsBetter)
        assertTrue(GameCatalog.find("B9")!!.lowerIsBetter)
    }

    @Test
    fun `C1, C2, C4, C5, C7, C9, C10 and C11 are playable, C6 still waits`() {
        listOf("C1", "C2", "C4", "C5", "C7", "C9", "C10", "C11").forEach { id ->
            val entry = GameCatalog.find(id)
            assertNotNull("$id fehlt im Katalog", entry)
            assertTrue("$id ist nicht spielbar", entry!!.playable)
        }
        assertTrue("C6 sollte noch nicht spielbar sein", GameCatalog.find("C6")?.playable == false)
    }

    @Test
    fun `C2, C7, C9 and C11 score fewer darts as the better result`() {
        listOf("C2", "C7", "C9", "C11").forEach { id ->
            assertTrue("$id sollte lowerIsBetter sein", GameCatalog.find(id)!!.lowerIsBetter)
        }
    }

    @Test
    fun `C4 defaults to double 20 and 100 darts`() {
        val entry = GameCatalog.find("C4")!!
        assertEquals(20, entry.defaultSettings.target)
        assertEquals(100, entry.defaultSettings.plannedDarts)
    }

    @Test
    fun `D1, D3, D4, D5, D7 and D8 are playable, D6 still waits`() {
        listOf("D1", "D3", "D4", "D5", "D7", "D8").forEach { id ->
            val entry = GameCatalog.find(id)
            assertNotNull("$id fehlt im Katalog", entry)
            assertTrue("$id ist nicht spielbar", entry!!.playable)
        }
        assertTrue("D6 sollte noch nicht spielbar sein", GameCatalog.find("D6")?.playable == false)
    }

    @Test
    fun `D1 and D7 score fewer darts as the better result`() {
        assertTrue(GameCatalog.find("D1")!!.lowerIsBetter)
        assertTrue(GameCatalog.find("D7")!!.lowerIsBetter)
    }

    @Test
    fun `D3 defaults to triple 20 and 100 darts`() {
        val entry = GameCatalog.find("D3")!!
        assertEquals(20, entry.defaultSettings.target)
        assertEquals(100, entry.defaultSettings.plannedDarts)
    }

    @Test
    fun `E1, E4, E5 and E6 are playable`() {
        listOf("E1", "E4", "E5", "E6").forEach { id ->
            val entry = GameCatalog.find(id)
            assertNotNull("$id fehlt im Katalog", entry)
            assertTrue("$id ist nicht spielbar", entry!!.playable)
        }
    }

    @Test
    fun `E1 and E5 score real bull points, E4 scores the longest streak`() {
        assertEquals(InputKind.CategoryPerDart, GameCatalog.find("E1")!!.factory!!.inputKind)
        assertEquals(InputKind.CategoryPerDart, GameCatalog.find("E5")!!.factory!!.inputKind)
        assertEquals(InputKind.CategoryPerDart, GameCatalog.find("E4")!!.factory!!.inputKind)
    }

    @Test
    fun `E6 cycles three darts over 33 planned visits`() {
        val entry = GameCatalog.find("E6")!!
        assertEquals(InputKind.FieldPerDart, entry.factory!!.inputKind)
        assertEquals(33, entry.defaultSettings.plannedVisits)
    }

    @Test
    fun `F1, F2 and F3 are playable, the other F exercises still wait`() {
        listOf("F1", "F2", "F3").forEach { id ->
            val entry = GameCatalog.find(id)
            assertNotNull("$id fehlt im Katalog", entry)
            assertTrue("$id ist nicht spielbar", entry!!.playable)
        }
        listOf("F4", "F5", "F8", "F9", "F11", "F14", "F15", "F16", "F17", "F18").forEach { id ->
            val entry = GameCatalog.find(id)
            assertNotNull("$id fehlt im Katalog", entry)
            assertTrue("$id sollte noch nicht spielbar sein", entry!!.playable == false)
        }
    }

    @Test
    fun `F1, F2 and F3 use a total score per visit`() {
        listOf("F1", "F2", "F3").forEach { id ->
            assertEquals(InputKind.TotalScore, GameCatalog.find(id)!!.factory!!.inputKind)
        }
    }

    @Test
    fun `F2 scores fewer darts as the better result, F1 and F3 do not`() {
        assertTrue(GameCatalog.find("F2")!!.lowerIsBetter)
        assertTrue(!GameCatalog.find("F1")!!.lowerIsBetter)
        assertTrue(!GameCatalog.find("F3")!!.lowerIsBetter)
    }

    @Test
    fun `an unknown id is not found`() {
        assertNull(GameCatalog.find("Z9"))
    }

    @Test
    fun `grouping keeps the order of the specification`() {
        val groups = GameCatalog.bySkill()
        assertEquals(SkillGroup.entries.toSet(), groups.keys)
        assertEquals(listOf("A2", "A5"), groups[SkillGroup.Scoring]!!.take(2).map { it.id })
    }
}
