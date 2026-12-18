package app.mydart.training

import org.junit.Assert.assertEquals
import org.junit.Test

/** Sichert die Vorgabe aus docs/UI_UX.md: genau fünf Bereiche in fester Reihenfolge. */
class AppSectionTest {

    @Test
    fun hasFiveSectionsInAgreedOrder() {
        val ids = AppSection.entries.map { it.id }
        assertEquals(listOf("start", "training", "match", "statistics", "profile"), ids)
    }

    @Test
    fun sectionIdsAreUnique() {
        val ids = AppSection.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
}
