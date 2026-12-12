package it.trotta.ticketonbus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import it.trotta.ticketonbus.R

// palette taken from www.trotta.it (css/style.css): brand red #de0000,
// dark gray text #3e3f40, accent yellow #ee9e07, light background #efede8.
// the site sets Lato and square corners everywhere, so typography and shapes
// mirror that.
private val Brand = Color(0xFFDE0000)
private val Accent = Color(0xFFEE9E07)
private val Positive = Color(0xFF1B7F3B)
private val Negative = Color(0xFFB3261E)

val LatoFamily = FontFamily(
    Font(R.font.lato_regular, FontWeight.Normal),
    Font(R.font.lato_bold, FontWeight.Bold),
    Font(R.font.lato_black, FontWeight.Black),
)

private val SiteTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = LatoFamily),
        displayMedium = displayMedium.copy(fontFamily = LatoFamily),
        displaySmall = displaySmall.copy(fontFamily = LatoFamily),
        headlineLarge = headlineLarge.copy(fontFamily = LatoFamily),
        headlineMedium = headlineMedium.copy(fontFamily = LatoFamily),
        headlineSmall = headlineSmall.copy(fontFamily = LatoFamily),
        titleLarge = titleLarge.copy(fontFamily = LatoFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp),
        titleMedium = titleMedium.copy(fontFamily = LatoFamily, fontWeight = FontWeight.Bold),
        titleSmall = titleSmall.copy(fontFamily = LatoFamily, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
        bodyLarge = bodyLarge.copy(fontFamily = LatoFamily),
        bodyMedium = bodyMedium.copy(fontFamily = LatoFamily),
        bodySmall = bodySmall.copy(fontFamily = LatoFamily),
        labelLarge = labelLarge.copy(fontFamily = LatoFamily, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
        labelMedium = labelMedium.copy(fontFamily = LatoFamily, fontWeight = FontWeight.Bold),
        labelSmall = labelSmall.copy(fontFamily = LatoFamily, fontWeight = FontWeight.Bold),
    )
}

private val LightColors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    secondary = Accent,
    onSecondary = Color(0xFF3A2400),
    // every role is spelled out: an unset Material 3 role falls back to the default purple
    secondaryContainer = Color(0xFFEFEDE8),
    onSecondaryContainer = Color(0xFF3E3F40),
    tertiary = Positive,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD6F0DC),
    onTertiaryContainer = Color(0xFF00210C),
    error = Negative,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFEFEDE8),
    onBackground = Color(0xFF3E3F40),
    surface = Color.White,
    onSurface = Color(0xFF3E3F40),
    surfaceVariant = Color(0xFFEBE8E2),
    onSurfaceVariant = Color(0xFF5A5D5F),
    outline = Color(0xFFCACACA),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4AB),
    onPrimary = Color(0xFF5C100A),
    primaryContainer = Color(0xFF7F2B24),
    onPrimaryContainer = Color(0xFFFFDAD5),
    secondary = Accent,
    onSecondary = Color(0xFF3A2400),
    secondaryContainer = Color(0xFF3E3F40),
    onSecondaryContainer = Color(0xFFEFEDE8),
    tertiary = Color(0xFF7FD79B),
    onTertiary = Color(0xFF00391A),
    tertiaryContainer = Color(0xFF1F4D2E),
    onTertiaryContainer = Color(0xFFD6F0DC),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1717),
    onBackground = Color(0xFFEAE3E1),
    surface = Color(0xFF201C1C),
    onSurface = Color(0xFFEAE3E1),
    surfaceVariant = Color(0xFF35302F),
    onSurfaceVariant = Color(0xFFCFC7C5),
    outline = Color(0xFF857C7B),
)

// the site is built on square panels: material3 Shapes cannot be rebuilt from
// outside the library, so squared corners are enforced per component instead

@Composable
fun TicketOnBusTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = SiteTypography,
        content = content,
    )
}
