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

/**
 * Smoked dark canvas matching the GlassLock matte-to-obsidian backdrop.
 */
@Composable
fun GlassScreenBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GlassColors.CanvasTop, GlassColors.CanvasBottom)
                )
            ),
        content = content
    )
}

/**
 * Smoked acrylic card with a subtle specular top-edge bevel and hairline border.
 */
@Composable
fun AcrylicCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val cardBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.08f),
            Color.White.copy(alpha = 0.025f),
            Color.White.copy(alpha = 0.045f)
        )
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.22f),
            Color.White.copy(alpha = 0.08f)
        )
    )

    Column(
        modifier = modifier
            .clip(shape)
            .background(GlassColors.SurfaceCard.copy(alpha = 0.85f))
            .background(cardBrush)
            .border(BorderStroke(1.dp, borderBrush), shape),
        content = content
    )
}

/**
 * Bevelled smoked glass pill container for status chips, search bars, and floating CTAs.
 */
@Composable
fun AcrylicPill(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val pillBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.13f),
            Color.White.copy(alpha = 0.04f),
            Color.White.copy(alpha = 0.07f)
        )
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.28f),
            Color.White.copy(alpha = 0.10f)
        )
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF181B22).copy(alpha = 0.86f))
            .background(pillBrush)
            .border(BorderStroke(1.dp, borderBrush), CircleShape)
            .then(clickModifier),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Magnific-inspired smoked acrylic squircle key with subtle upper-half curved reflection.
 */
@Composable
fun AcrylicKeyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.94f else 1f, label = "keyScale")
    val shape = RoundedCornerShape(cornerRadius)

    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            if (isPressed) GlassColors.Platinum.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.26f),
            Color.White.copy(alpha = 0.08f)
        )
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = Color.Transparent,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                if (isPressed) {
                    GlassColors.Platinum.copy(alpha = 0.14f)
                } else {
                    Color(0xFF171920)
                }
            )
            .drawBehind {
                // Subtle upper-half curved acrylic sheen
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
            .border(BorderStroke(1.dp, borderBrush), shape)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
