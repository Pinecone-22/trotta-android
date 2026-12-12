package it.trotta.ticketonbus.data

/**
 * The checks ticketonbus.trotta.it runs in the browser before it lets a registration through,
 * repeated here so the app can say what is wrong before anything is sent.
 */
object AccountRules {

    // site: /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z]).{8,}$/
    private val PASSWORD = Regex("""^(?=.*\d)(?=.*[a-z])(?=.*[A-Z]).{8,}$""")

    private val EMAIL = Regex("""^[^\s@<>()\[\]\\,;:"]+(\.[^\s@<>()\[\]\\,;:"]+)*@([A-Za-z0-9-]+\.)+[A-Za-z]{2,}$""")

    /** At least 8 characters, with a lowercase letter, a capital letter and a digit. */
    fun isValidPassword(password: String): Boolean = PASSWORD.matches(password)

    fun isValidEmail(email: String): Boolean = EMAIL.matches(email.trim())
}
