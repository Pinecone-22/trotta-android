package it.trotta.ticketonbus.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import it.trotta.ticketonbus.R
import androidx.compose.ui.unit.sp

// Components that reproduce www.trotta.it visuals: square white boxes with a
// thin gray border, solid red square buttons (hover tone #ba0303), dark gray
// footer with contact lines. Palette values come from the site's CSS.

private val SitePressedRed = Color(0xFFBA0303)
private val SiteBorderGray = Color(0xFFCACACA)
private val SiteFooterDark = Color(0xFF3E3F40)

@Composable
fun TrottaCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RectangleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, SiteBorderGray),
        modifier = modifier,
    ) {
        content()
    }
}

@Composable
fun TrottaCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RectangleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, SiteBorderGray),
        modifier = modifier,
    ) {
        content()
    }
}

// .btn-primary: #de0000 background, white text, pressed/hover #ba0303, radius 0
@Composable
fun TrottaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
            disabledContentColor = Color.White,
        ),
        modifier = modifier.height(48.dp),
    ) {
        content()
    }
}

// outline button: white background, red text, 2px red frame like .btn-default:after
@Composable
fun TrottaOutlineButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = if (enabled) Color.White else Color.White.copy(alpha = 0.6f),
        contentColor = MaterialTheme.colorScheme.primary,
        shape = RectangleShape,
        border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier.height(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

// section label in uppercase with the letter spacing used across trotta.it
@Composable
fun TrottaKicker(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        letterSpacing = 0.08.em,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

// homepage slider hero: full-width photo, dark bottom scrim, white Lato title
@Composable
fun TrottaHero(title: String, subtitle: String?, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(190.dp)) {
        Image(
            painter = painterResource(R.drawable.trotta_hero),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)),
                    ),
                ),
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.04.em,
                color = Color.White,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }
}

// dark footer block with company contacts, like the page footer on trotta.it
@Composable
fun TrottaFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SiteFooterDark)
            .padding(20.dp),
    ) {
        Text(
            "TROTTA BUS SERVICES",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.06.em,
            color = Color.White,
        )
        Text(
            "Via di Castel di Leva 116 – 00134 Roma",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.75f),
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            "+39 06 51600820 · info@trotta.it",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.75f),
        )
        SourceCredit(Modifier.padding(top = 10.dp))
        Text(
            stringResource(R.string.disclaimer_short),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.55f),
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
