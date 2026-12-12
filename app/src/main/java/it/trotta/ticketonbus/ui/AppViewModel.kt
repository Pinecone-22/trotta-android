package it.trotta.ticketonbus.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import it.trotta.ticketonbus.R
import it.trotta.ticketonbus.data.Account
import it.trotta.ticketonbus.data.CartItem
import it.trotta.ticketonbus.data.PaymentHandoff
import it.trotta.ticketonbus.data.SessionStore
import it.trotta.ticketonbus.data.Tenant
import it.trotta.ticketonbus.data.Ticket
import it.trotta.ticketonbus.data.TicketStatus
import it.trotta.ticketonbus.data.TrottaApi
import it.trotta.ticketonbus.data.TrottaException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Screen { LOGIN, REGISTER, RESET, ACCOUNT, HOME, BUY, WALLET, HISTORY, CART, TRANSIT, INFO }

data class UiState(
    val tenant: Tenant = Tenant.FIUMICINO,
    val screen: Screen = Screen.LOGIN,
    val account: Account? = null,
    val tickets: List<Ticket> = emptyList(),
    val history: List<Ticket> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val busy: Boolean = false,
    val refreshing: Boolean = false,
    val message: UiMessage? = null,
    val error: UiMessage? = null,
    val lastEmail: String? = null,
    val savedPassword: String? = null,
    val rememberPassword: Boolean = false,
    val loaded: Boolean = false,
    val language: AppLanguage = AppLanguage.SYSTEM,
)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val session = SessionStore(app)
    private val prefs = it.trotta.ticketonbus.data.AppPreferences(app)
    private val api = TrottaApi(session)

    private val _state = MutableStateFlow(
        UiState(
            tenant = session.tenant,
            lastEmail = session.lastEmail,
            savedPassword = if (session.rememberPassword) session.savedPassword else null,
            rememberPassword = session.rememberPassword,
            language = AppLanguage.fromTag(prefs.language),
        ),
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        restoreSession()
    }

    private fun restoreSession() = viewModelScope.launch {
        val tenant = session.tenant
        _state.update { it.copy(busy = true) }
        val result = runCatching { api.account(tenant) }
        val account = result.getOrNull()
        if (account == null) {
            _state.update {
                it.copy(
                    account = null, screen = Screen.LOGIN, busy = false, loaded = true,
                    // not being signed in is normal; failing to find out is worth saying
                    error = if (result.isFailure) networkFailure() else it.error,
                )
            }
        } else {
            _state.update { it.copy(account = account, screen = Screen.HOME, busy = false, loaded = true) }
            refresh(showSpinner = false)
        }
    }

    fun login(email: String, password: String, rememberPassword: Boolean = true) = viewModelScope.launch {
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = UiMessage.Res(R.string.msg_login_missing)) }
            return@launch
        }
        val tenant = _state.value.tenant
        _state.update { it.copy(busy = true, error = null) }
        runCatching { api.login(tenant, email.trim(), password) }
            .onSuccess { account ->
                _state.update {
                    it.copy(account = account, screen = Screen.HOME, busy = false, lastEmail = email.trim())
                }
                // "ricorda password": keep it (or drop it) according to the checkbox,
                // inside the same encrypted prefs file as the session cookies
                session.rememberPassword = rememberPassword
                session.savedPassword = if (rememberPassword) password else null
                refresh(showSpinner = false)
            }
            .onFailure { e -> _state.update { it.copy(busy = false, error = describe(e)) } }
    }

    /** Creates a customer account on the site; signs in if the site does so itself. */
    fun register(firstName: String, lastName: String, email: String, password: String) =
        viewModelScope.launch {
            val tenant = _state.value.tenant
            _state.update { it.copy(busy = true, error = null) }
            runCatching { api.register(tenant, firstName, lastName, email, password) }
                .onSuccess { reply ->
                    val account = reply.account
                    when {
                        account != null -> {
                            _state.update {
                                it.copy(account = account, screen = Screen.HOME, busy = false, lastEmail = email.trim())
                            }
                            refresh(showSpinner = false)
                        }
                        reply.accepted -> _state.update {
                            it.copy(
                                screen = Screen.LOGIN, busy = false, lastEmail = email.trim(),
                                message = reply.text?.take(SITE_TEXT_LIMIT)?.let(UiMessage::Raw)
                                    ?: UiMessage.Res(R.string.msg_register_sent),
                            )
                        }
                        else -> _state.update {
                            it.copy(busy = false, error = UiMessage.Res(R.string.msg_register_failed))
                        }
                    }
                }
                .onFailure { e -> _state.update { it.copy(busy = false, error = describe(e)) } }
        }

    /** Removes the password kept on this device; signing in will ask for it again. */
    fun forgetSavedPassword() {
        session.savedPassword = null
        session.rememberPassword = false
        _state.update {
            it.copy(
                savedPassword = null, rememberPassword = false,
                message = UiMessage.Res(R.string.msg_password_forgotten),
            )
        }
    }

    /** Asks the site to e-mail a link for choosing a new password. */
    fun requestPasswordReset(email: String) = viewModelScope.launch {
        val tenant = _state.value.tenant
        _state.update { it.copy(busy = true, error = null) }
        runCatching { api.requestPasswordReset(tenant, email) }
            .onSuccess { reply ->
                if (reply.accepted) {
                    _state.update {
                        it.copy(
                            // someone already signed in asked from their account page
                            screen = if (it.account != null) Screen.ACCOUNT else Screen.LOGIN,
                            busy = false, lastEmail = email.trim(),
                            message = reply.text?.take(SITE_TEXT_LIMIT)?.let(UiMessage::Raw)
                                ?: UiMessage.Res(R.string.msg_reset_sent),
                        )
                    }
                } else {
                    _state.update { it.copy(busy = false, error = UiMessage.Res(R.string.msg_reset_failed)) }
                }
            }
            .onFailure { e -> _state.update { it.copy(busy = false, error = describe(e)) } }
    }

    fun logout() = viewModelScope.launch {
        val tenant = _state.value.tenant
        _state.update { it.copy(busy = true) }
        runCatching { api.logout(tenant) }
        _state.update {
            it.copy(
                account = null, screen = Screen.LOGIN, busy = false,
                tickets = emptyList(), history = emptyList(), cart = emptyList(),
                message = UiMessage.Res(R.string.msg_logged_out),
            )
        }
    }

    fun switchTenant(tenant: Tenant) {
        if (tenant == _state.value.tenant) return
        session.tenant = tenant
        _state.update {
            it.copy(
                tenant = tenant, account = null, screen = Screen.LOGIN,
                tickets = emptyList(), history = emptyList(), cart = emptyList(), error = null,
            )
        }
    }

    fun refresh(showSpinner: Boolean = true) = viewModelScope.launch {
        val tenant = _state.value.tenant
        if (_state.value.account == null) return@launch
        if (showSpinner) _state.update { it.copy(refreshing = true) }
        runCatching {
            coroutineScope {
                val tickets = async { api.activeTickets(tenant) }
                val history = async { api.history(tenant) }
                val cart = async { api.cart(tenant) }
                Triple(tickets.await(), history.await(), cart.await())
            }
        }
            .onSuccess { (tickets, history, cart) ->
                _state.update {
                    // the user may have signed out or switched service while this was in flight
                    if (it.account == null || it.tenant != tenant) {
                        it.copy(refreshing = false)
                    } else {
                        it.copy(tickets = tickets, history = history, cart = cart, refreshing = false)
                    }
                }
            }
            .onFailure { e ->
                _state.update {
                    val stale = it.account == null || it.tenant != tenant
                    it.copy(refreshing = false, error = if (stale) it.error else describe(e))
                }
            }
    }

    fun reserve(count: Int, onReady: (PaymentHandoff) -> Unit) = viewModelScope.launch {
        val tenant = _state.value.tenant
        _state.update { it.copy(busy = true, error = null) }
        runCatching { api.reserve(tenant, count) }
            .onSuccess { handoff ->
                _state.update {
                    it.copy(
                        busy = false,
                        screen = Screen.CART,
                        message = UiMessage.Res(R.string.msg_reservation_created),
                    )
                }
                refresh(showSpinner = false)
                onReady(handoff)
            }
            .onFailure { e -> _state.update { it.copy(busy = false, error = describe(e)) } }
    }

    fun activate(ticket: Ticket, busNumber: String) = viewModelScope.launch {
        val tenant = _state.value.tenant
        _state.update { it.copy(busy = true, error = null) }
        runCatching { api.activate(tenant, ticket, busNumber.trim()) }
            .onSuccess { updated ->
                val message = if (updated == null) {

                    UiMessage.Res(R.string.msg_ticket_validated)
                } else if (updated.status == TicketStatus.ACTIVE) {
                    UiMessage.Res(R.string.msg_ticket_validated)
                } else {
                    UiMessage.Res(updated.status.labelRes)
                }
                _state.update { current ->
                    current.copy(
                        busy = false,
                        tickets = if (updated == null) {
                            current.tickets
                        } else {
                            current.tickets.map { if (it.guid == updated.guid) updated else it }
                        },
                        message = message,
                    )
                }
                refresh(showSpinner = false)
            }
            .onFailure { e -> _state.update { it.copy(busy = false, error = describe(e)) } }
    }

    fun setLanguage(language: AppLanguage) {
        prefs.language = language.tag
        _state.update { it.copy(language = language) }
    }

    fun go(screen: Screen) {
        _state.update { it.copy(screen = screen) }
        if (screen == Screen.WALLET || screen == Screen.HISTORY || screen == Screen.CART) {
            refresh(showSpinner = false)
        }
    }

    /** A page of the operator's site for the current service, e.g. the privacy notice. */
    fun siteUrl(page: String): String = api.pageUrl(_state.value.tenant, page)

    fun printUrl(guid: String): String = api.printUrl(_state.value.tenant, guid)

    fun consumeAlert() = _state.update { it.copy(message = null, error = null) }

    private fun describe(e: Throwable): UiMessage = when (e) {
        is TrottaException -> e.messageRes?.let { UiMessage.Res(it) }
            ?: e.message?.takeIf { it.isNotBlank() }?.let(UiMessage::Raw) ?: networkFailure()
        is IllegalArgumentException ->
            e.message?.takeIf { it.isNotBlank() }?.let(UiMessage::Raw) ?: networkFailure()
        else -> networkFailure()
    }

    private companion object {
        /** Longest piece of the site's own (Italian) text worth showing in a snackbar. */
        const val SITE_TEXT_LIMIT = 280
    }

    private fun networkFailure() = UiMessage.Res(R.string.msg_network_error)
}
