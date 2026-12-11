package it.trotta.ticketonbus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palette taken from the colours the operator's ticket site itself uses: a strong red, charcoal,
// warm grey and an orange accent. Every role is spelled out - an unset Material 3 role falls back
// to the default purple baseline, which is how chips and banners used to come out lilac.
private val Red = Color(0xFFDE0000)
private val Charcoal = Color(0xFF3E3F40)
private val WarmGrey = Color(0xFFEFEDE8)
private val Positive = Color(0xFF1B7F3B)
private val Negative = Color(0xFFB3261E)

private val LightColors = lightColorScheme(
    primary = Red,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD4),
    onPrimaryContainer = Color(0xFF410000),
    secondary = Charcoal,
    onSecondary = Color.White,
    secondaryContainer = WarmGrey,
    onSecondaryContainer = Charcoal,
    tertiary = Positive,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD6F0DC),
    onTertiaryContainer = Color(0xFF00210C),
    error = Negative,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF8F6F3),
    onBackground = Color(0xFF2B2C2D),
    surface = Color.White,
    onSurface = Color(0xFF2B2C2D),
    surfaceVariant = WarmGrey,
    onSurfaceVariant = Color(0xFF5A5B5C),
    outline = Color(0xFFB5B0A8),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4A8),
    onPrimary = Color(0xFF690000),
    primaryContainer = Color(0xFF930000),
    onPrimaryContainer = Color(0xFFFFDAD4),
    secondary = Color(0xFFD2CFCA),
    onSecondary = Color(0xFF30302F),
    secondaryContainer = Charcoal,
    onSecondaryContainer = WarmGrey,
    tertiary = Color(0xFF7FD79B),
    onTertiary = Color(0xFF00391A),
    tertiaryContainer = Color(0xFF1F4D2E),
    onTertiaryContainer = Color(0xFFD6F0DC),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF171819),
    onBackground = Color(0xFFE6E3DE),
    surface = Color(0xFF202122),
    onSurface = Color(0xFFE6E3DE),
    surfaceVariant = Charcoal,
    onSurfaceVariant = Color(0xFFCFCBC4),
    outline = Color(0xFF8A8782),
)

@Composable
fun TicketOnBusTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content,
    )
}
