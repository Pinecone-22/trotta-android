package it.trotta.ticketonbus.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.trotta.ticketonbus.R
import it.trotta.ticketonbus.data.transit.Departure
import it.trotta.ticketonbus.data.transit.Departures
import it.trotta.ticketonbus.data.transit.Geo
import it.trotta.ticketonbus.data.transit.TransitLine
import it.trotta.ticketonbus.data.transit.TransitService
import it.trotta.ticketonbus.data.transit.TransitStop

@Composable
fun TransitApp(state: TransitUiState, vm: TransitViewModel, onOpenUrl: (String) -> Unit, onExit: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result -> vm.onPermissionResult(result.values.any { it }) }

    val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    LaunchedEffect(Unit) {
        if (state.location == null && !state.locationDenied) permissionLauncher.launch(permissions)
    }
    // a tap on "Use my location" while the permission is missing asks for it again
    LaunchedEffect(state.permissionRequests) {
        if (state.permissionRequests > 0) permissionLauncher.launch(permissions)
    }

    val message = state.message?.resolve()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            vm.consumeMessage()
        }
    }

    BackHandler { if (!vm.back()) onExit() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            AnimatedContent(
                targetState = state.screen,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 16 })
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "transitScreen",
            ) { screen ->
                when (screen) {
                    TransitScreen.NEARBY -> NearbyScreen(state, vm, onExit)
                    TransitScreen.STOPS -> StopsScreen(state, vm)
                    TransitScreen.STOP -> StopDetailScreen(state, vm, onOpenUrl)
                    TransitScreen.LINES -> LinesScreen(state, vm)
                    TransitScreen.LINE -> LineDetailScreen(state, vm)
                }
            }
            AnimatedVisibility(
                visible = state.loading,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NearbyScreen(state: TransitUiState, vm: TransitViewModel, onExit: () -> Unit) {
    val network = vm.network
    val nearby = vm.nearby(60)
    val favourites = vm.favouriteStops()
    val nowMinutes = state.now.hour * 60 + state.now.minute

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.transit_title),
            subtitle = network?.name,
            onBack = onExit,
            actions = {
                IconButton(onClick = { vm.requestLocation() }) {
                    Icon(Icons.Filled.LocationOn, contentDescription = stringResource(R.string.action_use_location))
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NetworkPicker(state, vm)
            QuickActions(vm)

            if (favourites.isNotEmpty()) {
                Text(
                    stringResource(R.string.favourites_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                favourites.forEach { stop ->
                    StopRow(
                        stop = stop,
                        subtitle = stop.lines.takeIf { it.isNotEmpty() }
                            ?.map { stringResource(R.string.line_label, it) }
                            ?.joinToString(" · "),
                        departures = vm.departures(stop.id, 2),
                        nowMinutes = nowMinutes,
                        onClick = { vm.openStop(stop.id) },
                    )
                }
            }

            when {
                state.locating -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.transit_locating), style = MaterialTheme.typography.bodyMedium)
                }

                state.location == null -> TrottaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            stringResource(R.string.transit_nearby),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            stringResource(
                                if (state.locationDenied) {
                                    R.string.transit_location_denied
                                } else {
                                    R.string.transit_location_prompt
                                },
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TrottaButton(onClick = { vm.requestLocation() }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.action_use_location))
                        }
                        TrottaOutlineButton(onClick = { vm.go(TransitScreen.STOPS) }, modifier = Modifier.fillMaxWidth()) {
                            val count = network?.stops?.size ?: 0
                            Text(pluralStringResource(R.plurals.n_stops, count, count))
                        }
                    }
                }

                else -> {
                    Text(
                        stringResource(R.string.transit_nearby),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (nearby.isEmpty()) {
                        EmptyState(stringResource(R.string.transit_nearby_empty))
                    }
                    nearby.take(20).forEach { item ->
                        val walk = Geo.walkMinutes(item.distanceMeters)
                        StopRow(
                            stop = item.stop,
                            subtitle = "${Geo.formatDistance(item.distanceMeters)} · " +
                                pluralStringResource(R.plurals.walk_minutes, walk, walk),
                            departures = vm.departures(item.stop.id, 2),
                            nowMinutes = nowMinutes,
                            onClick = { vm.openStop(item.stop.id) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetworkPicker(state: TransitUiState, vm: TransitViewModel) {
    if (state.networks.size <= 1) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        state.networks.forEach { network ->
            SelectableChip(
                label = "${network.name} (${network.stops.size})",
                selected = network.id == state.networkId,
                onClick = { vm.selectNetwork(network.id) },
            )
        }
    }
}

@Composable
private fun QuickActions(vm: TransitViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TrottaOutlineButton(onClick = { vm.go(TransitScreen.STOPS) }, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.action_search_stops))
        }
        TrottaOutlineButton(onClick = { vm.go(TransitScreen.LINES) }, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.action_lines_times))
        }
    }
}

@Composable
private fun StopsScreen(state: TransitUiState, vm: TransitViewModel) {
    val results = vm.searchResults()
    val nowMinutes = state.now.hour * 60 + state.now.minute
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.stops_title),
            subtitle = vm.network?.name,
            onBack = { vm.go(TransitScreen.NEARBY) },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::setQuery,
                label = { Text(stringResource(R.string.stops_search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
            )
            Text(
                pluralStringResource(R.plurals.n_stops, results.size, results.size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            results.take(300).forEach { stop ->
                val distance = state.location?.let {
                    Geo.formatDistance(Geo.distanceMeters(it.lat, it.lon, stop.lat, stop.lon))
                }
                StopRow(
                    stop = stop,
                    subtitle = listOfNotNull(
                        distance,
                        stop.lines.takeIf { it.isNotEmpty() }
                            ?.map { stringResource(R.string.line_label, it) }
                            ?.joinToString(" · "),
                    ).joinToString(" · ").ifBlank { null },
                    departures = emptyList(),
                    nowMinutes = nowMinutes,
                    onClick = { vm.openStop(stop.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StopRow(
    stop: TransitStop,
    subtitle: String?,
    departures: List<Departure>,
    nowMinutes: Int,
    onClick: () -> Unit,
) {
    TrottaCard(modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stop.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (departures.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        departures.forEach { dep -> NextBusChip(dep) }
                    }
                }
            }
            Text("›", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun NextBusChip(departure: Departure) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shape = RoundedCornerShape(3.dp),
    ) {
        Text(
            text = buildString {
                append("L").append(departure.lineId).append(" ").append(departure.time)
            },
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StopDetailScreen(state: TransitUiState, vm: TransitViewModel, onOpenUrl: (String) -> Unit) {
    val stop = vm.stop(state.stopId)
    if (stop == null) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(title = stringResource(R.string.stops_title), onBack = { vm.back() })
            Column(Modifier.padding(16.dp)) { EmptyState(stringResource(R.string.stops_none_scheduled)) }
        }
        return
    }
    val lines = vm.network?.lines.orEmpty().filter { it.id in stop.lines }
    val departures = vm.departures(stop.id, 24)
    val user = state.location
    val nowMinutes = state.now.hour * 60 + state.now.minute
    val today = departures.filter { it.dayOffset == 0 }
    val tomorrow = departures.filter { it.dayOffset > 0 }
    val isFavourite = stop.id in state.favourites
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stop.name,
            subtitle = vm.network?.name,
            onBack = { vm.back() },
            actions = {
                val starScale = rememberBounceScale(isFavourite)
                IconButton(onClick = { vm.toggleFavourite(stop.id) }) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = stringResource(
                            if (isFavourite) R.string.favourite_remove else R.string.favourite_add,
                        ),
                        tint = if (isFavourite) {
                            Color(0xFFFFC043)
                        } else {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                        },
                        modifier = Modifier.graphicsLayer(scaleX = starScale, scaleY = starScale),
                    )
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (stop.code.isNotBlank()) LineChip(stringResource(R.string.stop_code_label, stop.code))
                if (stop.approx) ChipWarning(stringResource(R.string.chip_approx))
                stop.lines.forEach { LineChip(stringResource(R.string.line_label, it)) }
            }

            Text(
                stringResource(R.string.stop_next),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (departures.isEmpty()) {
                EmptyState(stringResource(R.string.stops_none_scheduled))
            }
            if (today.isNotEmpty()) {
                Text(
                    stringResource(R.string.label_today),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                today.forEach { dep -> DepartureRow(dep, nowMinutes) }
            }
            if (tomorrow.isNotEmpty()) {
                Text(
                    stringResource(R.string.label_tomorrow),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                tomorrow.take(8).forEach { dep -> DepartureRow(dep, nowMinutes) }
            }

            Text(
                stringResource(R.string.transit_times_per_line),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (lines.isEmpty()) {
                EmptyState(stringResource(R.string.transit_no_lines_for_stop))
            }
            lines.forEach { line ->
                LineTimesCard(line, stop) { vm.openLine(line.id) }
            }
            SourceCredit()
        }
    }
}

@Composable
private fun DepartureRow(departure: Departure, nowMinutes: Int) {
    TrottaCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LineChip(stringResource(R.string.line_label, departure.lineId))
                    Spacer(Modifier.width(8.dp))
                    Text(departure.time, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (departure.dayOffset > 0) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.label_tomorrow_lower),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (departure.heading.isNotBlank()) {
                    Text(
                        departure.heading,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                countdownLabel(departure.time, departure.dayOffset, nowMinutes),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun countdownLabel(time: String, dayOffset: Int, nowMinutes: Int): String {
    val minutes = Departures.parseMinutes(time) ?: return ""
    val delta = minutes - nowMinutes + dayOffset * 24 * 60
    return when {
        delta < 0 -> ""
        delta == 0 -> stringResource(R.string.countdown_now)
        delta < 60 -> stringResource(R.string.countdown_minutes, delta)
        else -> stringResource(R.string.countdown_hours, delta / 60, delta % 60)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LineTimesCard(line: TransitLine, stop: TransitStop, onOpenLine: () -> Unit) {
    TrottaCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(line.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    if (line.description.isNotBlank()) {
                        Text(
                            line.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(onClick = onOpenLine) { Text(stringResource(R.string.action_lines_times)) }
            }
            HorizontalDivider()
            line.services.forEach { service ->
                val column = Departures.stopTime(service, stop.id)
                if (column != null && column.times.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            service.runsOn.forEach { LineChip(stringResource(it.labelRes)) }
                            LineChip(stringResource(service.season.labelRes))
                        }
                        Text(
                            column.times.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LinesScreen(state: TransitUiState, vm: TransitViewModel) {
    val network = vm.network
    val query = state.lineQuery.trim().lowercase()
    val lines = network?.lines.orEmpty()
        .filter { query.isEmpty() || it.name.lowercase().contains(query) || it.description.lowercase().contains(query) }
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.lines_title),
            subtitle = network?.name,
            onBack = { vm.go(TransitScreen.NEARBY) },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val note = network?.hoursNote.orEmpty()
            if (note.isNotBlank()) WarningBanner(note)
            OutlinedTextField(
                value = state.lineQuery,
                onValueChange = vm::setLineQuery,
                label = { Text(stringResource(R.string.lines_filter_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
            )
            if (lines.isEmpty()) EmptyState(stringResource(R.string.lines_none))
            lines.forEach { line ->
                LineSummaryCard(line) { vm.openLine(line.id) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LineSummaryCard(line: TransitLine, onClick: () -> Unit) {
    val runs = line.services.sumOf { it.departures }
    val days = line.services.flatMap { it.runsOn }.distinct()
    val seasons = line.services.map { it.season }.distinct()
    val first = line.services.firstOrNull()
    TrottaCard(modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    line.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    pluralStringResource(R.plurals.n_runs, runs, runs),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (line.description.isNotBlank()) {
                Text(
                    line.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (first != null) {
                Text(
                    stringResource(
                        R.string.line_from_to,
                        first.stops.firstOrNull()?.stopName.orEmpty(),
                        first.stops.lastOrNull()?.stopName.orEmpty(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                days.forEach { LineChip(stringResource(it.labelRes)) }
                seasons.forEach { LineChip(stringResource(it.labelRes)) }
            }
        }
    }
}

@Composable
private fun LineDetailScreen(state: TransitUiState, vm: TransitViewModel) {
    val line = vm.line(state.lineId)
    if (line == null) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(title = stringResource(R.string.lines_title), onBack = { vm.back() })
            Column(Modifier.padding(16.dp)) { EmptyState(stringResource(R.string.lines_none)) }
        }
        return
    }
    val stops = line.stops
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = line.name,
            subtitle = line.description.ifBlank { vm.network?.name.orEmpty() },
            onBack = { vm.back() },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(
                    R.string.line_summary,
                    line.services.size,
                    line.services.sumOf { it.departures },
                    stops.size,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            line.services.forEach { service -> ServiceCard(service, vm) }
            SourceCredit()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceCard(service: TransitService, vm: TransitViewModel) {
    TrottaCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                service.runsOn.forEach { LineChip(stringResource(it.labelRes)) }
                LineChip(stringResource(service.season.labelRes))
                Text(
                    pluralStringResource(R.plurals.n_runs, service.departures, service.departures),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (service.heading.isNotBlank()) {
                Text(
                    service.heading,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            HorizontalDivider()
            Text(
                stringResource(R.string.service_stops_times),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            service.stops.forEach { st ->
                val stop = vm.stop(st.stopId)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = stop != null) { stop?.let { vm.openStop(it.id) } },
                ) {
                    Text(
                        st.stopName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    if (st.times.isNotEmpty()) {
                        Text(
                            st.times.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LineChip(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(3.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun ChipWarning(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(3.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
