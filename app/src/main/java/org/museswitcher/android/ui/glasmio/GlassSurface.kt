package org.museswitcher.android.ui.glasmio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Glassmorphism rendering tier.
 * - [LIGHT]: Zero-overhead GPU-friendly glassmorphism (no shadow blur layer on cards,
 *   single-pass translucent fill + crisp specular hairline border). Runs smoothly at 60fps
 *   even on low-end Android phones.
 * - [RICH]: Powerful glassmorphism with deeper ambient shadow, multi-stop specular catchlight,
 *   and stronger accent-tinted inner rim.
 */
enum class GlassQuality {
    LIGHT,
    RICH;

    companion object {
        fun fromKey(key: String): GlassQuality =
            if (key.equals("rich", ignoreCase = true)) RICH else LIGHT
    }
}

/**
 * Reusable lightweight glassmorphism surface modifier for cards, pills, and floating bars.
 *
 * Uses pure Compose vector gradients and hairline strokes rather than expensive offscreen
 * backdrop capture or RenderEffect blur passes, keeping frame times tiny on budget devices.
 */
fun Modifier.musesGlassSurface(
    shape: Shape,
    isDark: Boolean,
    accentColor: Color,
    reduceTransparency: Boolean = false,
    glassDiffusion: Float = 0.22f,
    quality: GlassQuality = GlassQuality.LIGHT,
    cornerRadiusDp: Dp = 16.dp,
    useElevation: Boolean = true,
): Modifier {
    val d = glassDiffusion.coerceIn(0f, 1f)
    val isRich = quality == GlassQuality.RICH && !reduceTransparency

    // Higher transparency by default (lower base alpha when diffusion is low)
    val topAlpha = when {
        reduceTransparency -> 0.97f
        isRich && isDark -> (0.34f + d * 0.40f).coerceIn(0.28f, 0.86f)
        isRich && !isDark -> (0.38f + d * 0.38f).coerceIn(0.30f, 0.88f)
        isDark -> (0.30f + d * 0.42f).coerceIn(0.24f, 0.82f)
        else -> (0.34f + d * 0.42f).coerceIn(0.28f, 0.84f)
    }
    val bottomAlpha = when {
        reduceTransparency -> 0.99f
        isRich && isDark -> (0.44f + d * 0.36f).coerceIn(0.36f, 0.90f)
        isRich && !isDark -> (0.48f + d * 0.34f).coerceIn(0.40f, 0.90f)
        isDark -> (0.38f + d * 0.38f).coerceIn(0.32f, 0.86f)
        else -> (0.44f + d * 0.36f).coerceIn(0.38f, 0.88f)
    }

    val base = if (isDark) Color(0xFF1A1F2B) else Color(0xFFFFFFFF)
    val borderTop = when {
        reduceTransparency && isDark -> Color(0xFF394152)
        reduceTransparency && !isDark -> Color(0xFFD2D6DF)
        isRich && isDark -> Color.White.copy(alpha = 0.34f)
        isRich && !isDark -> Color.White.copy(alpha = 0.96f)
        isDark -> Color.White.copy(alpha = 0.22f)
        else -> Color.White.copy(alpha = 0.82f)
    }
    val borderBottom = when {
        reduceTransparency && isDark -> Color(0xFF282E3D)
        reduceTransparency && !isDark -> Color(0xFFC5CAD5)
        isDark -> Color.White.copy(alpha = 0.06f)
        else -> Color.Black.copy(alpha = 0.08f)
    }

    val shadowMod = if (useElevation) {
        val elev = when {
            reduceTransparency -> 3.dp
            isRich -> 14.dp
            else -> 4.dp // Lightweight shadow for low-end devices
        }
        val shadowColor = if (isDark) {
            Color.Black.copy(alpha = if (isRich) 0.50f else 0.28f)
        } else {
            Color.Black.copy(alpha = if (isRich) 0.16f else 0.07f)
        }
        Modifier.shadow(
            elevation = elev,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor,
        )
    } else {
        Modifier
    }

    val fillBrush = if (isRich) {
        Brush.verticalGradient(
            colors = listOf(
                base.copy(alpha = topAlpha),
                accentColor.copy(alpha = if (isDark) 0.09f else 0.04f)
                    .let { tint ->
                        Color(
                            red = (base.red * (1f - tint.alpha) + tint.red * tint.alpha).coerceIn(0f, 1f),
                            green = (base.green * (1f - tint.alpha) + tint.green * tint.alpha).coerceIn(0f, 1f),
                            blue = (base.blue * (1f - tint.alpha) + tint.blue * tint.alpha).coerceIn(0f, 1f),
                            alpha = (topAlpha + bottomAlpha) * 0.5f,
                        )
                    },
                base.copy(alpha = bottomAlpha),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                base.copy(alpha = topAlpha),
                base.copy(alpha = bottomAlpha),
            ),
        )
    }

    val borderStrokeWidth = if (reduceTransparency) 1.dp else if (isRich) 1.dp else 0.75.dp

    return this
        .then(shadowMod)
        .clip(shape)
        .background(brush = fillBrush)
        .then(
            if (isRich) {
                Modifier.drawBehind {
                    val r = cornerRadiusDp.toPx().coerceAtMost(size.height / 2f)
                    // Top specular catchlight sheen (only in Rich mode to keep Light mode ultra fast)
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.14f else 0.48f),
                                accentColor.copy(alpha = if (isDark) 0.05f else 0.025f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = size.height * 0.58f,
                        ),
                        cornerRadius = CornerRadius(r, r),
                    )
                    // Inner rim stroke
                    val strokePx = 0.85.dp.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(colors = listOf(borderTop, borderBottom)),
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(size.width - strokePx, size.height - strokePx),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = strokePx),
                    )
                }
            } else {
                Modifier.border(
                    width = borderStrokeWidth,
                    brush = Brush.verticalGradient(colors = listOf(borderTop, borderBottom)),
                    shape = shape,
                )
            },
        )
}

/**
 * Convenience shape helper for continuous-feeling glass cards.
 */
fun glassCardShape(radius: Dp = 18.dp): RoundedCornerShape = RoundedCornerShape(radius)
