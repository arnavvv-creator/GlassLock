package dev.pranav.applock.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.pranav.applock.data.repository.PreferencesRepository

enum class GlassStyle(
    val key: String,
    val label: String,
    val shortLabel: String,
    val description: String,
    val isLight: Boolean
) {
    SMOKED_GLASS(
        PreferencesRepository.STYLE_SMOKED_GLASS,
        "Smoked Glass",
        "Smoked",
        "Original dark acrylic squircles & bevelled glass",
        false
    ),
    IOS_DARK(
        PreferencesRepository.STYLE_IOS_DARK,
        "iOS Liquid Glass (Dark)",
        "iOS Dark",
        "Obsidian #09090B mesh orbs & circular frosted keys",
        false
    ),
    IOS_LIGHT(
        PreferencesRepository.STYLE_IOS_LIGHT,
        "iOS Liquid Glass (Light)",
        "iOS Light",
        "Airy frosted white glass for daytime",
        true
    );

    companion object {
        fun fromKey(key: String): GlassStyle =
            entries.firstOrNull { it.key == key } ?: IOS_DARK
    }
}

enum class GlassAccent(
    val key: String,
    val label: String,
    val color: Color,
    val onColor: Color
) {
    APPLE_GREEN(PreferencesRepository.ACCENT_PLATINUM, "Apple Green", Color(0xFF34C759), Color.White),
    ICE_BLUE(PreferencesRepository.ACCENT_ICE_BLUE, "iOS Blue", Color(0xFF0A84FF), Color.White),
    VIOLET(PreferencesRepository.ACCENT_VIOLET, "Indigo", Color(0xFF5E5CE6), Color.White),
    AMBER(PreferencesRepository.ACCENT_AMBER, "Warm Amber", Color(0xFFFF9F0A), Color(0xFF1C1304)),
    CRIMSON(PreferencesRepository.ACCENT_CRIMSON, "Signal Red", Color(0xFFFF375F), Color.White);

    companion object {
        fun fromKey(key: String): GlassAccent =
            entries.firstOrNull { it.key == key } ?: APPLE_GREEN
    }
}

object ThemeState {
    var currentStyle by mutableStateOf(GlassStyle.IOS_DARK)
    var currentAccent by mutableStateOf(GlassAccent.APPLE_GREEN)
    var isAmoled by mutableStateOf(false)
}

object GlassColors {
    val isLight: Boolean
        get() = ThemeState.currentStyle.isLight

    val CanvasTop: Color
        get() = when {
            isLight -> Color(0xFFF2F5FB)
            ThemeState.isAmoled -> Color(0xFF000000)
            ThemeState.currentStyle == GlassStyle.SMOKED_GLASS -> Color(0xFF0D0F13)
            else -> Color(0xFF09090B)
        }

    val CanvasBottom: Color
        get() = when {
            isLight -> Color(0xFFE8EEF9)
            ThemeState.isAmoled -> Color(0xFF000000)
            ThemeState.currentStyle == GlassStyle.SMOKED_GLASS -> Color(0xFF07080B)
            else -> Color(0xFF09090B)
        }

    val SurfaceCard: Color
        get() = when {
            isLight -> Color(0x52FFFFFF)
            ThemeState.isAmoled -> Color(0x14FFFFFF)
            ThemeState.currentStyle == GlassStyle.SMOKED_GLASS -> Color(0x8C14161B)
            else -> Color(0x14FFFFFF)
        }

    val SurfaceElevated: Color
        get() = if (isLight) Color(0x70FFFFFF) else Color(0x22FFFFFF)

    val PrimaryText: Color
        get() = if (isLight) Color(0xFF0F172A) else Color(0xFFFFFFFF)

    val MutedTextColor: Color
        get() = if (isLight) Color(0xFF475569) else Color(0xA6FFFFFF)

    val CardBorderColor: Color
        get() = if (isLight) Color(0x4DFFFFFF) else Color(0x24FFFFFF)

    val Platinum = Color(0xFFE4E4E7)
    val PlatinumBright = Color(0xFFF4F4F5)
    val MutedText = Color(0xFF9CA3AF)
    val ErrorCrimson = Color(0xFFFF453A)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppLockTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val accent = ThemeState.currentAccent
    val style = ThemeState.currentStyle

    val colorScheme = if (style.isLight) {
        lightColorScheme(
            primary = accent.color,
            onPrimary = accent.onColor,
            primaryContainer = accent.color.copy(alpha = 0.16f),
            onPrimaryContainer = GlassColors.PrimaryText,
            secondary = accent.color.copy(alpha = 0.85f),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = GlassColors.PrimaryText,
            background = GlassColors.CanvasBottom,
            onBackground = GlassColors.PrimaryText,
            surface = GlassColors.CanvasTop,
            onSurface = GlassColors.PrimaryText,
            surfaceVariant = GlassColors.SurfaceElevated,
            onSurfaceVariant = GlassColors.MutedTextColor,
            surfaceContainer = GlassColors.CanvasTop,
            surfaceContainerLow = GlassColors.CanvasBottom,
            surfaceContainerHigh = GlassColors.SurfaceCard,
            surfaceContainerHighest = GlassColors.SurfaceElevated,
            outline = Color(0x280F172A),
            outlineVariant = Color(0x140F172A),
            error = GlassColors.ErrorCrimson,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = accent.color,
            onPrimary = accent.onColor,
            primaryContainer = Color(0xFF23262F),
            onPrimaryContainer = Color.White,
            secondary = accent.color.copy(alpha = 0.85f),
            onSecondary = accent.onColor,
            secondaryContainer = Color(0xFF1D2028),
            onSecondaryContainer = GlassColors.Platinum,
            tertiary = Color(0xFFA1A1AA),
            background = GlassColors.CanvasBottom,
            onBackground = Color.White,
            surface = GlassColors.CanvasTop,
            onSurface = Color.White,
            surfaceVariant = GlassColors.SurfaceElevated,
            onSurfaceVariant = GlassColors.MutedTextColor,
            surfaceContainer = GlassColors.CanvasTop,
            surfaceContainerLow = GlassColors.CanvasBottom,
            surfaceContainerHigh = GlassColors.SurfaceCard,
            surfaceContainerHighest = GlassColors.SurfaceElevated,
            outline = Color(0x28FFFFFF),
            outlineVariant = Color(0x16FFFFFF),
            error = GlassColors.ErrorCrimson,
            onError = Color.White
        )
    }

    val shapes = Shapes(largeIncreased = RoundedCornerShape(32.dp))

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = shapes,
        content = content,
        motionScheme = MotionScheme.expressive()
    )
}
