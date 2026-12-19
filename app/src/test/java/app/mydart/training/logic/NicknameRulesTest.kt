package app.mydart.training.logic

import org.junit.Assert.assertEquals
import org.junit.Test

/** Spitzname: Leerzeichen am Rand zählen nicht, das Limit ist großzügig (100 Zeichen). */
class NicknameRulesTest {

    @Test
    fun `normal name is accepted`() {
        assertEquals(NicknameCheck.Ok, NicknameRules.check("Julia"))
    }

    @Test
    fun `empty name is rejected`() {
        assertEquals(NicknameCheck.Empty, NicknameRules.check(""))
    }

    @Test
    fun `name with only spaces is rejected as empty`() {
        assertEquals(NicknameCheck.Empty, NicknameRules.check("   "))
    }

    @Test
    fun `surrounding spaces are removed`() {
        assertEquals("Julia", NicknameRules.clean("  Julia "))
    }

    @Test
    fun `name of exactly the maximum length is accepted`() {
        assertEquals(NicknameCheck.Ok, NicknameRules.check("a".repeat(NicknameRules.MAX_LENGTH)))
    }

    @Test
    fun `name one character over the maximum is rejected`() {
        assertEquals(NicknameCheck.TooLong, NicknameRules.check("a".repeat(NicknameRules.MAX_LENGTH + 1)))
    }

    @Test
    fun `spaces around a maximum length name do not count`() {
        assertEquals(NicknameCheck.Ok, NicknameRules.check("  " + "a".repeat(NicknameRules.MAX_LENGTH) + "  "))
    }

    @Test
    fun `an emoji counts as one character, not two`() {
        // Ein Emoji besteht in UTF-16 aus zwei Einheiten, soll aber wie ein Zeichen zählen.
        val name = "\uD83C\uDFAF".repeat(NicknameRules.MAX_LENGTH)
        assertEquals(NicknameCheck.Ok, NicknameRules.check(name))
    }
}
