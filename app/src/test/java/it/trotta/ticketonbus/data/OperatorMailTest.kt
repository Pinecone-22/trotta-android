package it.trotta.ticketonbus.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class OperatorMailTest {

    private fun field(url: String, name: String): String {
        val query = url.substringAfter('?')
        val raw = query.split('&').first { it.startsWith("$name=") }.substringAfter('=')
        return URLDecoder.decode(raw.replace("%20", "+"), "UTF-8")
    }

    @Test
    fun `the link goes to the information office with subject and text filled in`() {
        val url = OperatorMail.mailtoUrl("Mario Rossi", "mario@example.it")
        assertTrue(url.startsWith("mailto:info@trotta.it?"))
        assertEquals("Richiesta sul mio account Ticket on Bus", field(url, "subject"))
        val body = field(url, "body")
        assertTrue(body.contains("Nome: Mario Rossi"))
        assertTrue(body.contains("E-mail: mario@example.it"))
        assertTrue(body.contains("correggere o cancellare"))
    }

    @Test
    fun `spaces are written as percent-20 and missing details are left out`() {
        val url = OperatorMail.mailtoUrl(null, "")
        assertFalse("a plus sign would show up literally in the mail app", url.contains("+"))
        val body = field(url, "body")
        assertFalse(body.contains("Nome:"))
        assertFalse(body.contains("E-mail:"))
    }
}
