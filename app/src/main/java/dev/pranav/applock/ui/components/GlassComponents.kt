package dev.pranav.applock.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.pranav.applock.ui.theme.GlassColors
import dev.pranav.applock.ui.theme.GlassStyle
import dev.pranav.applock.ui.theme.ThemeState

/**
 * iOS Liquid Glass backdrop: #09090B (Dark) or #F2F5FB (Light) with soft ambient mesh light orbs.
 */
@Composable
fun GlassScreenBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isLight = GlassColors.isLight
    val isAmoled = ThemeState.isAmoled && !isLight

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GlassColors.CanvasTop, GlassColors.CanvasBottom)
                )
            )
            .drawBehind {
                if (!isAmoled) {
                    val isSmoked = ThemeState.currentStyle == GlassStyle.SMOKED_GLASS
                    val topOrbColor = when {
                        isLight -> Color(0x5260A5FA)
                        isSmoked -> Color(0x36475569)
                        else -> Color(0x47334155)
                    }
                    val bottomOrbColor = when {
                        isLight -> Color(0x45818CF8)
                        isSmoked -> Color(0x29334155)
                        else -> Color(0x384F46E5)
                    }

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(topOrbColor, Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.14f),
                            radius = size.width * 0.72f
                        ),
                        radius = size.width * 0.72f,
                        center = Offset(size.width * 0.18f, size.height * 0.14f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(bottomOrbColor, Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.82f),
                            radius = size.width * 0.75f
                        ),
                        radius = size.width * 0.75f,
                        center = Offset(size.width * 0.86f, size.height * 0.82f)
                    )
                }
            },
        content = content
    )
}

/**
 * iOS Liquid Glass card with frosted fill and diagonal specular highlight rim.
 */
@Composable
fun AcrylicCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val isLight = GlassColors.isLight
    val borderBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(Color.White.copy(alpha = 0.95f), Color(0x1E0F172A))
        } else {
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.06f))
        }
    )

    Column(
        modifier = modifier
            .clip(shape)
            .background(GlassColors.SurfaceCard)
            .border(BorderStroke(1.dp, borderBrush), shape),
        content = content
    )
}

/**
 * Bevelled iOS Liquid Glass pill container.
 */
@Composable
fun AcrylicPill(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isLight = GlassColors.isLight
    val borderBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(Color.White.copy(alpha = 0.95f), Color(0x220F172A))
        } else {
            listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.08f))
        }
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (isLight) Color.White.copy(alpha = 0.44f) else Color.White.copy(alpha = 0.10f))
            .border(BorderStroke(1.dp, borderBrush), CircleShape)
            .then(clickModifier),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * iOS Circular Frosted Keypad button: rgba(255,255,255,0.08) in Dark or 0.72 White in Light,
 * flashing smoothly on tap with diagonal specular rim.
 */
@Composable
fun AcrylicKeyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 100.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.94f else 1f, label = "keyScale")
    val isLight = GlassColors.isLight
    val isSmoked = ThemeState.currentStyle == GlassStyle.SMOKED_GLASS
    val keyShape = if (isSmoked) RoundedCornerShape(20.dp) else CircleShape

    val borderBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(
                Color.White,
                Color(0x220F172A)
            )
        } else {
            listOf(
                Color.White.copy(alpha = if (isPressed) 0.55f else 0.34f),
                Color.White.copy(alpha = 0.06f)
            )
        }
    )

    val baseBg = when {
        isLight && isPressed -> Color.White.copy(alpha = 0.76f)
        isLight -> Color.White.copy(alpha = 0.38f)
        isSmoked && isPressed -> Color.White.copy(alpha = 0.22f)
        isSmoked -> Color(0x7A171920)
        isPressed -> Color.White.copy(alpha = 0.28f)
        else -> Color.White.copy(alpha = 0.08f)
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = keyShape,
        color = Color.Transparent,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(keyShape)
            .background(baseBg)
            .drawBehind {
                if (isSmoked) {
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.13f),
                                Color.White.copy(alpha = 0.01f)
                            )
                        ),
                        topLeft = Offset(-size.width * 0.12f, -size.height * 0.42f),
                        size = Size(size.width * 1.24f, size.height * 0.78f)
                    )
                }
            }
            .border(BorderStroke(1.dp, borderBrush), keyShape)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
