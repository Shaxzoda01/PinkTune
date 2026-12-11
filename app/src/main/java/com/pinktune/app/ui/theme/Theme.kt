package com.pinktune.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The PinkTune palette (from the project brief) plus a few pastel helpers for covers. */
object PinkColors {
    val Bg = Color(0xFFFFF5F8)
    val Primary = Color(0xFFF2A7C0)
    val Secondary = Color(0xFFF9DCE6)
    val Accent = Color(0xFFE989AD)
    val White = Color(0xFFFFFFFF)
    val Text = Color(0xFF59464F)
    val TextSecondary = Color(0xFFA58B96)
}

private val PinkScheme = lightColorScheme(
    primary = PinkColors.Accent,
    onPrimary = Color.White,
    secondary = PinkColors.Primary,
    onSecondary = Color.White,
    background = PinkColors.Bg,
    onBackground = PinkColors.Text,
    surface = Color.White,
    onSurface = PinkColors.Text,
    surfaceVariant = PinkColors.Secondary,
    onSurfaceVariant = PinkColors.TextSecondary,
    secondaryContainer = PinkColors.Secondary,
    onSecondaryContainer = PinkColors.Text,
    outline = PinkColors.Primary
)

private val PinkTypography = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    bodySmall = TextStyle(fontSize = 12.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
)

private val PinkShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp)
)

@Composable
fun PinkTuneTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PinkScheme, typography = PinkTypography, shapes = PinkShapes, content = content)
}
