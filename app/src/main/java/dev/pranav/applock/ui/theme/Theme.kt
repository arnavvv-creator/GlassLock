package dev.pranav.applock.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object GlassColors {
    val CanvasTop = Color(0xFF0D0F13)
    val CanvasBottom = Color(0xFF07080B)
    val SurfaceCard = Color(0xFF14161B)
    val SurfaceElevated = Color(0xFF1C1F26)
    val Platinum = Color(0xFFE4E4E7)
    val PlatinumBright = Color(0xFFF4F4F5)
    val HairlineBorder = Color(0x22FFFFFF)
    val SpecularTop = Color(0x40FFFFFF)
    val MutedText = Color(0xFF9CA3AF)
    val ErrorCrimson = Color(0xFFF43F5E)
}

private val SmokedAcrylicColorScheme = darkColorScheme(
    primary = GlassColors.Platinum,
    onPrimary = Color(0xFF111318),
    primaryContainer = Color(0xFF23262F),
    onPrimaryContainer = GlassColors.PlatinumBright,
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF111318),
    secondaryContainer = Color(0xFF1D2028),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFFA1A1AA),
    background = GlassColors.CanvasBottom,
    onBackground = GlassColors.PlatinumBright,
    surface = GlassColors.CanvasTop,
    onSurface = GlassColors.PlatinumBright,
    surfaceVariant = GlassColors.SurfaceElevated,
    onSurfaceVariant = GlassColors.MutedText,
    surfaceContainer = GlassColors.CanvasTop,
    surfaceContainerLow = GlassColors.CanvasBottom,
    surfaceContainerHigh = GlassColors.SurfaceCard,
    surfaceContainerHighest = GlassColors.SurfaceElevated,
    outline = Color(0x28FFFFFF),
    outlineVariant = Color(0x16FFFFFF),
    error = GlassColors.ErrorCrimson,
    onError = Color.White
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppLockTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val shapes = Shapes(largeIncreased = RoundedCornerShape(32.dp))

    MaterialExpressiveTheme(
        colorScheme = SmokedAcrylicColorScheme,
        typography = Typography,
        shapes = shapes,
        content = content,
        motionScheme = MotionScheme.expressive()
    )
}
