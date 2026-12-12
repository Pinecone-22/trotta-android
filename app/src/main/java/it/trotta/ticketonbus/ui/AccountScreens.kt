package it.trotta.ticketonbus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import it.trotta.ticketonbus.R
import it.trotta.ticketonbus.data.AccountRules
import it.trotta.ticketonbus.data.OperatorMail

/**
 * Creating an account happens on the operator's own site: this screen collects the same fields as
 * its registration page and sends them there. Mistakes are only flagged after the first attempt
 * to send, so nobody is shouted at while still typing.
 */
@Composable
internal fun RegisterScreen(state: UiState, vm: AppViewModel, onOpenUrl: (String) -> Unit) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf(state.lastEmail.orEmpty()) }
    // passwords are deliberately not rememberSaveable: saved state can outlive the screen
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var reveal by rememberSaveable { mutableStateOf(false) }
    var tried by rememberSaveable { mutableStateOf(false) }

    val firstOk = firstName.isNotBlank()
    val lastOk = lastName.isNotBlank()
    val emailOk = AccountRules.isValidEmail(email)
    val passwordOk = AccountRules.isValidPassword(password)
    val confirmOk = confirm.isNotEmpty() && confirm == password

    fun submit() {
        tried = true
        if (firstOk && lastOk && emailOk && passwordOk && confirmOk && !state.busy) {
            vm.register(firstName, lastName, email, password)
        }
    }

    val required = stringResource(R.string.error_field_required)
    val visual = if (reveal) VisualTransformation.None else PasswordVisualTransformation()
    val revealToggle: @Composable () -> Unit = {
        TextButton(onClick = { reveal = !reveal }) {
            Text(stringResource(if (reveal) R.string.action_hide else R.string.action_show))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding(),
    ) {
        ScreenHeader(
            title = stringResource(R.string.register_title),
            subtitle = stringResource(state.tenant.labelRes),
            onBack = { vm.go(Screen.LOGIN) },
        )
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.register_intro), style = MaterialTheme.typography.bodyMedium)

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text(stringResource(R.string.field_first_name)) },
                singleLine = true,
                isError = tried && !firstOk,
                supportingText = if (tried && !firstOk) ({ Text(required) }) else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
            )
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text(stringResource(R.string.field_last_name)) },
                singleLine = true,
                isError = tried && !lastOk,
                supportingText = if (tried && !lastOk) ({ Text(required) }) else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.field_email)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                isError = tried && !emailOk,
                supportingText = if (tried && !emailOk) ({ Text(stringResource(R.string.error_email_invalid)) }) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.field_password)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                visualTransformation = visual,
                trailingIcon = revealToggle,
                isError = tried && !passwordOk,
                supportingText = {
                    Text(
                        stringResource(
                            if (tried && !passwordOk) R.string.error_password_invalid else R.string.password_rules,
                        ) + if (tried && !passwordOk) " " + stringResource(R.string.password_rules) else "",
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
            )
            OutlinedTextField(
                value = confirm,
                onValueChange = { confirm = it },
                label = { Text(stringResource(R.string.field_password_confirm)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                visualTransformation = visual,
                isError = tried && !confirmOk,
                supportingText = if (tried && !confirmOk) ({ Text(stringResource(R.string.error_password_mismatch)) }) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
            )

            WarningBanner(stringResource(R.string.register_privacy_note))
            // the operator's registration page carries the full privacy notice
            TextButton(
                onClick = { onOpenUrl(vm.siteUrl("registration")) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_read_privacy))
            }

            TrottaButton(
                onClick = { submit() },
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_register))
            }
        }
    }
}

/** Asks the site to e-mail the link for choosing a new password. */
@Composable
internal fun ResetPasswordScreen(state: UiState, vm: AppViewModel) {
    var email by rememberSaveable { mutableStateOf(state.lastEmail.orEmpty()) }
    var tried by rememberSaveable { mutableStateOf(false) }
    val emailOk = AccountRules.isValidEmail(email)

    fun submit() {
        tried = true
        if (emailOk && !state.busy) vm.requestPasswordReset(email)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding(),
    ) {
        ScreenHeader(
            title = stringResource(R.string.reset_title),
            subtitle = stringResource(state.tenant.labelRes),
            onBack = { vm.go(if (state.account != null) Screen.ACCOUNT else Screen.LOGIN) },
        )
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.reset_intro), style = MaterialTheme.typography.bodyMedium)

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.field_email)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                isError = tried && !emailOk,
                supportingText = if (tried && !emailOk) ({ Text(stringResource(R.string.error_email_invalid)) }) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
            )

            TrottaButton(
                onClick = { submit() },
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_send_reset_link))
            }
        }
    }
}

/**
 * What the app knows about the signed-in account, and the few things that can be done about it.
 * The operator's site offers no way to edit or delete an account, so correcting a name or
 * deleting the account goes through a prepared message to the operator.
 */
@Composable
internal fun AccountScreen(state: UiState, vm: AppViewModel, onOpenUrl: (String) -> Unit) {
    var confirmSignOut by remember { mutableStateOf(false) }
    if (confirmSignOut) {
        SignOutDialog(
            onConfirm = {
                confirmSignOut = false
                vm.logout()
            },
            onDismiss = { confirmSignOut = false },
        )
    }
    val name = state.account?.fullName
    val email = state.lastEmail

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.account_title),
            subtitle = stringResource(state.tenant.labelRes),
            onBack = { vm.go(Screen.HOME) },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TrottaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccountRow(stringResource(R.string.account_name), name.orEmpty())
                    if (!email.isNullOrBlank()) AccountRow(stringResource(R.string.account_email), email)
                    AccountRow(stringResource(R.string.account_service), stringResource(state.tenant.labelRes))
                }
            }

            TrottaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        stringResource(R.string.account_password_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        stringResource(R.string.account_change_password_body),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    TrottaOutlineButton(
                        onClick = {
                            // with no e-mail on record, ask for it on the reset screen instead
                            if (email.isNullOrBlank()) vm.go(Screen.RESET) else vm.requestPasswordReset(email)
                        },
                        enabled = !state.busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.account_change_password))
                    }
                    if (!state.savedPassword.isNullOrEmpty()) {
                        Text(
                            stringResource(R.string.account_saved_password),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { vm.forgetSavedPassword() }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.account_forget_password))
                        }
                    }
                }
            }

            TrottaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        stringResource(R.string.account_data_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(stringResource(R.string.account_data_body), style = MaterialTheme.typography.bodySmall)
                    TrottaOutlineButton(
                        onClick = { onOpenUrl(OperatorMail.mailtoUrl(name, email)) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.account_write_to_operator))
                    }
                }
            }

            TrottaButton(onClick = { confirmSignOut = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_sign_out))
            }
        }
    }
}

@Composable
private fun AccountRow(label: String, value: String) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}
