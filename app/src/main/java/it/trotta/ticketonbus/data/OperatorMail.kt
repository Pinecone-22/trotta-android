package it.trotta.ticketonbus.data

import java.net.URLEncoder

/**
 * The operator's site has no page for correcting or deleting a customer account, so the way to ask
 * is a message to its information office (address taken from the contacts page on trotta.it).
 * The text is always Italian: it goes to an Italian company, whatever language the app is in.
 */
object OperatorMail {

    const val ADDRESS = "info@trotta.it"

    private const val SUBJECT = "Richiesta sul mio account Ticket on Bus"

    fun body(name: String?, email: String?): String = buildString {
        appendLine("Buongiorno,")
        appendLine()
        appendLine("vorrei far correggere o cancellare il mio account Ticket on Bus.")
        appendLine()
        if (!name.isNullOrBlank()) appendLine("Nome: ${name.trim()}")
        if (!email.isNullOrBlank()) appendLine("E-mail: ${email.trim()}")
        appendLine()
        appendLine("Descrivo qui sotto cosa serve:")
        appendLine()
        append("Grazie.")
    }

    /** A mailto: link with subject and text already filled in. */
    fun mailtoUrl(name: String?, email: String?): String =
        "mailto:$ADDRESS?subject=${encode(SUBJECT)}&body=${encode(body(name, email))}"

    // URLEncoder writes a space as '+', which mail apps would show literally
    private fun encode(text: String) = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
}
