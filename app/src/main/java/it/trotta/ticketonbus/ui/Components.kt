package it.trotta.ticketonbus.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.trotta.ticketonbus.R
import it.trotta.ticketonbus.data.Ticket
import it.trotta.ticketonbus.data.TicketStatus
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val ITALIAN_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

// the site prints validity times in Italian local time, wherever the phone happens to be
private val SITE_ZONE: ZoneId = ZoneId.of("Europe/Rome")

fun parseItalianDateTime(raw: String?): LocalDateTime? =
    raw?.trim()?.takeIf { it.isNotEmpty() }
        ?.let { runCatching { LocalDateTime.parse(it, ITALIAN_DATE) }.getOrNull() }

// white navbar with the Trotta logo, like www.trotta.it; page title below,
// closed by the brand red rule used across the site
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
                Image(
                    painter = painterResource(R.drawable.trotta_logo),
                    contentDescription = null,
                    modifier = Modifier.height(26.dp),
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun SourceCredit(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Text(
        text = stringResource(R.string.source_credit),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .clickable { uriHandler.openUri("https://www.trotta.it") }
            .padding(vertical = 2.dp),
    )
}

@Composable
fun StatusChip(status: TicketStatus) {
    val (background, foreground) = when (status) {
        TicketStatus.ACTIVE -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.onTertiary
        TicketStatus.NOT_ACTIVE -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        TicketStatus.PENDING -> MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.onSecondary
        TicketStatus.EXPIRED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        TicketStatus.UNKNOWN -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(color = background, contentColor = foreground, shape = RoundedCornerShape(3.dp)) {
        Text(
            text = stringResource(status.labelRes),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun rememberRemaining(validTo: String?): String? {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    val end = remember(validTo) { parseItalianDateTime(validTo) }
    val endMillis = end?.atZone(SITE_ZONE)?.toInstant()?.toEpochMilli()
    LaunchedEffect(endMillis) {
        if (endMillis == null) return@LaunchedEffect
        while (true) {
            now = System.currentTimeMillis()
            if (now >= endMillis) break
            delay(1_000)
        }
    }
    if (endMillis == null) return null
    val remaining = endMillis - now
    if (remaining <= 0) return stringResource(R.string.expired_label)
    val totalSeconds = remaining / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%dh %02dm".format(hours, minutes)
    } else {
        "%dm %02ds".format(minutes, seconds)
    }
}

@Composable
fun TicketCard(
    ticket: Ticket,
    printUrl: String?,
    onActivate: (() -> Unit)?,
    onOpenUrl: (String) -> Unit,
) {
    val remaining = if (ticket.status == TicketStatus.ACTIVE) rememberRemaining(ticket.validTo) else null

    TrottaCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ticket.number,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (ticket.issuedOn != null) {
                        Text(
                            text = ticket.issuedOn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StatusChip(ticket.status)
            }

            HorizontalDivider()

            ticket.bookedAt?.let { InfoRow(stringResource(R.string.label_booking), it) }
            ticket.purchasedAt?.let { InfoRow(stringResource(R.string.label_purchase), it) }
            ticket.validityMinutes?.let {
                InfoRow(stringResource(R.string.label_validity), stringResource(R.string.validity_minutes, it))
            }
            ticket.validFrom?.let { InfoRow(stringResource(R.string.label_valid_from), it) }
            ticket.validTo?.let { InfoRow(stringResource(R.string.label_expires), it) }
            remaining?.let { InfoRow(stringResource(R.string.label_remaining), it) }
            ticket.price?.let { InfoRow(stringResource(R.string.label_price), it) }
            ticket.transaction?.let { InfoRow(stringResource(R.string.label_transaction), it) }
            ticket.paymentId?.let { InfoRow(stringResource(R.string.label_payment_id), it) }

            if (onActivate != null) {
                Spacer(Modifier.height(2.dp))
                TrottaButton(onClick = onActivate, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_validate_on_bus))
                }
            }

            if (printUrl != null) {
                TextButton(onClick = { onOpenUrl(printUrl) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_qr))
                }
            }
        }
    }
}

@Composable
fun EmptyState(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
fun WarningBanner(text: String, tint: Color = MaterialTheme.colorScheme.secondaryContainer) {
    Surface(color = tint, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(12.dp),
        )
    }
}

/**
 * Fades and slides its content in once, the first time it enters composition under a given
 * [key] (a ticket GUID, a line id, ...). Reusing the same key across a recomposition (a refresh
 * that returns the same items) does not replay the animation, so it only plays for content that
 * is actually new on screen.
 */
@Composable
fun EnterAnimated(key: Any, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val visible = remember(key) { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 8 },
        modifier = modifier,
    ) {
        content()
    }
}

/** A short spring bounce every time [value] changes, skipping the very first composition. */
@Composable
fun <T> rememberBounceScale(value: T): Float {
    val scale = remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    val seen = remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(value) {
        if (seen.value) scale.floatValue = 1.3f else seen.value = true
    }
    val animated by animateFloatAsState(
        targetValue = scale.floatValue,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 300f),
        finishedListener = { scale.floatValue = 1f },
        label = "bounce",
    )
    return animated
}
