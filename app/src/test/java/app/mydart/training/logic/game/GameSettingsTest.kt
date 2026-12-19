package app.mydart.training.logic.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Das kleine Schlüssel-Wert-Format für übungseigene Einstellungen. */
class GameSettingsTest {

    @Test
    fun `an extra can be written and read back`() {
        val settings = GameSettings().withExtra("seed", "42")
        assertEquals("42", settings.extra("seed"))
    }

    @Test
    fun `writing the same key again replaces the value`() {
        val settings = GameSettings().withExtra("seed", "1").withExtra("seed", "2")
        assertEquals("2", settings.extra("seed"))
        assertEquals("seed=2", settings.extras)
    }

    @Test
    fun `several keys live side by side`() {
        val settings = GameSettings().withExtra("seed", "7").withExtra("lives", "10")
        assertEquals("7", settings.extra("seed"))
        assertEquals("10", settings.extra("lives"))
    }

    @Test
    fun `an unknown key has no value`() {
        assertNull(GameSettings().extra("seed"))
        assertNull(GameSettings().withExtra("seed", "1").extra("lives"))
    }

    @Test
    fun `separators are not allowed inside a value`() {
        val result = runCatching { GameSettings().withExtra("seed", "a;b") }
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }
}
