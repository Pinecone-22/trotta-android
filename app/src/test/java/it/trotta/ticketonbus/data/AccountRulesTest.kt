package it.trotta.ticketonbus.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountRulesTest {

    @Test
    fun `a password needs 8 characters with a lowercase, a capital and a digit`() {
        assertTrue(AccountRules.isValidPassword("Abcdefg1"))
        assertTrue(AccountRules.isValidPassword("Minkia123."))
        assertFalse("too short", AccountRules.isValidPassword("Abcde1"))
        assertFalse("no digit", AccountRules.isValidPassword("Abcdefgh"))
        assertFalse("no capital", AccountRules.isValidPassword("abcdefg1"))
        assertFalse("no lowercase", AccountRules.isValidPassword("ABCDEFG1"))
        assertFalse("empty", AccountRules.isValidPassword(""))
    }

    @Test
    fun `e-mail addresses are checked like the site does`() {
        assertTrue(AccountRules.isValidEmail("nome.cognome@example.it"))
        assertTrue(AccountRules.isValidEmail("  nome@example.com  "))
        assertFalse(AccountRules.isValidEmail("nome@"))
        assertFalse(AccountRules.isValidEmail("nome@example"))
        assertFalse(AccountRules.isValidEmail("nome example@example.it"))
        assertFalse(AccountRules.isValidEmail(""))
    }
}
