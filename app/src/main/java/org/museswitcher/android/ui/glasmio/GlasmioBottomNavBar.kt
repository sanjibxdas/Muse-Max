package org.museswitcher.android.ui.glasmio

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Exact Glasmio navigation bar geometry constants.
 * Mirrors `Glasmio/glasmio-ui/.../GlassBottomBar.kt` and `GlasmioTabBar.kt`.
 */
object GlasmioNavDefaults {
    val PortraitSurfaceHeight: Dp = 58.dp
    val HorizontalSurfaceHeight: Dp = 44.dp
    val ContentInset: Dp = 4.dp
    val PortraitSideMargin: Dp = 16.dp
    val HorizontalSideMargin: Dp = 12.dp
    val BottomMargin: Dp = 10.dp
    val DetachedGap: Dp = 8.dp
}

enum class GlasmioNavStyle {
    PORTRAIT,
    HORIZONTAL;

    val surfaceHeight: Dp
        get() = if (this == HORIZONTAL) GlasmioNavDefaults.HorizontalSurfaceHeight else GlasmioNavDefaults.PortraitSurfaceHeight

    val sideMargin: Dp
        get() = if (this == HORIZONTAL) GlasmioNavDefaults.HorizontalSideMargin else GlasmioNavDefaults.PortraitSideMargin

    val iconSize: Dp
        get() = if (this == HORIZONTAL) 18.dp else 22.dp

    companion object {
        fun fromKey(key: String): GlasmioNavStyle =
            if (key.equals("horizontal", ignoreCase = true)) HORIZONTAL else PORTRAIT
    }
}

@Immutable
data class GlasmioNavItem<T>(
    val key: T,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val badgeCount: Int = 0,
)

@Immutable
data class GlasmioTrailingAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * Faithful native Kotlin + Jetpack Compose port of Glasmio's floating Liquid Glass
 * bottom navigation bar (`GlasmioNavigationBarWithTrailingItem`).
 *
 * Features:
 * - Exact capsule geometry (58dp Portrait stacked / 44dp Horizontal side-by-side)
 * - Continuous horizontal drag + spring-animated sliding pill indicator
 * - Specular top rim highlight + layered translucent frost driven by `glassDiffusion` (0f..1f)
 * - Full `reduceTransparency` high-contrast solid fallback (matching Glasmio Settings)
 * - Optional detached trailing circular glass action button (`separateTrailingAction`)
 * - Works on Android 8.0+ (API 26+) with zero unsupported SDK requirements
 */
@Composable
fun <T> GlasmioBottomNavBar(
    items: List<GlasmioNavItem<T>>,
    selectedKey: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    style: GlasmioNavStyle = GlasmioNavStyle.PORTRAIT,
    reduceTransparency: Boolean = false,
    glassDiffusion: Float = 0.22f,
    glassQuality: GlassQuality = GlassQuality.LIGHT,
    trailingAction: GlasmioTrailingAction? = null,
    separateTrailingAction: Boolean = true,
    applyWindowInsets: Boolean = true,
) {
    if (items.isEmpty()) return

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accentColor = MaterialTheme.colorScheme.primary
    val diffusion = glassDiffusion.coerceIn(0f, 1f)
    val barHeight = style.surfaceHeight
    val inset = GlasmioNavDefaults.ContentInset
    val showDetached = trailingAction != null && separateTrailingAction
    val showInlineTrailing = trailingAction != null && !separateTrailingAction

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyWindowInsets) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = style.sideMargin)
            .padding(bottom = GlasmioNavDefaults.BottomMargin),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GlasmioNavDefaults.DetachedGap),
    ) {
        // Main floating Liquid Glass capsule bar
        Box(
            modifier = Modifier
                .weight(1f)
                .height(barHeight)
                .musesGlassSurface(
                    shape = CircleShape,
                    isDark = isDark,
                    accentColor = accentColor,
                    reduceTransparency = reduceTransparency,
                    glassDiffusion = diffusion,
                    quality = glassQuality,
                    cornerRadiusDp = barHeight / 2f,
                ),
        ) {
            val selectedIndex = items.indexOfFirst { it.key == selectedKey }.coerceAtLeast(0)
            val totalSlots = items.size + if (showInlineTrailing) 1 else 0
            val indicatorAnim = remember { Animatable(selectedIndex.toFloat()) }
            val dragPressScale = remember { Animatable(1f) }
            var isDragging by remember { mutableStateOf(false) }
            var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
            val scope = rememberCoroutineScope()

            LaunchedEffect(selectedIndex) {
                if (!isDragging) {
                    indicatorAnim.animateTo(
                        targetValue = selectedIndex.toFloat(),
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = 420f,
                        ),
                    )
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inset),
            ) {
                val density = LocalDensity.current
                val totalWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                val slotWidthPx = totalWidthPx / totalSlots.toFloat()
                val slotWidthDp = maxWidth / totalSlots.toFloat()
                val maxItemIndex = (items.size - 1).coerceAtLeast(0)
                val currentPos = if (isDragging) dragFraction else indicatorAnim.value

                // Sliding Liquid Glass / Solid Pill Indicator
                val pillFill = when {
                    reduceTransparency && isDark -> Color(0xFF3A3F4B)
                    reduceTransparency && !isDark -> Color(0xFFE7E9EE)
                    isDark -> Color.White.copy(alpha = 0.14f + diffusion * 0.06f)
                    else -> Color.Black.copy(alpha = 0.06f + diffusion * 0.04f)
                }
                val pillRim = when {
                    reduceTransparency -> Color.Transparent
                    isDark -> Color.White.copy(alpha = 0.24f)
                    else -> Color.White.copy(alpha = 0.85f)
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset((currentPos * slotWidthPx).roundToInt(), 0) }
                        .width(slotWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val s = dragPressScale.value
                            scaleX = s + if (isDragging) 0.04f else 0f
                            scaleY = s
                        }
                        .clip(CircleShape)
                        .background(pillFill)
                        .border(
                            width = if (reduceTransparency) 0.dp else 0.75.dp,
                            color = pillRim,
                            shape = CircleShape,
                        ),
                )

                // Interactive Row of tabs + drag gesture (Glasmio navigation-drag behavior)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(items.size, totalSlots) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    isDragging = true
                                    val idx = (offset.x / slotWidthPx - 0.5f)
                                        .coerceIn(0f, maxItemIndex.toFloat())
                                    dragFraction = idx
                                    scope.launch {
                                        dragPressScale.animateTo(
                                            1.03f,
                                            spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
                                        )
                                    }
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    val idx = (change.position.x / slotWidthPx - 0.5f)
                                        .coerceIn(0f, maxItemIndex.toFloat())
                                    dragFraction = idx
                                },
                                onDragEnd = {
                                    val target = dragFraction.roundToInt().coerceIn(0, maxItemIndex)
                                    isDragging = false
                                    scope.launch {
                                        dragPressScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 460f))
                                    }
                                    scope.launch {
                                        indicatorAnim.snapTo(dragFraction)
                                        indicatorAnim.animateTo(
                                            target.toFloat(),
                                            spring(dampingRatio = 0.78f, stiffness = 420f),
                                        )
                                    }
                                    onSelected(items[target].key)
                                },
                                onDragCancel = {
                                    isDragging = false
                                    scope.launch {
                                        dragPressScale.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 420f))
                                        indicatorAnim.animateTo(
                                            selectedIndex.toFloat(),
                                            spring(dampingRatio = 0.78f, stiffness = 420f),
                                        )
                                    }
                                },
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = item.key == selectedKey ||
                            (isDragging && dragFraction.roundToInt() == index)
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        val tapScale by animateFloatAsState(
                            targetValue = if (pressed) 0.92f else 1f,
                            animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
                            label = "tabScale",
                        )

                        val contentColor = when {
                            isSelected -> accentColor
                            reduceTransparency && isDark -> Color(0xFFD1D5DB)
                            reduceTransparency && !isDark -> Color(0xFF1F2937)
                            isDark -> Color.White.copy(alpha = 0.74f)
                            else -> Color(0xFF1A1D24).copy(alpha = 0.72f)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = tapScale
                                    scaleY = tapScale
                                }
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    role = Role.Tab,
                                ) { onSelected(item.key) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (style == GlasmioNavStyle.HORIZONTAL) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.icon,
                                        contentDescription = item.label,
                                        tint = contentColor,
                                        modifier = Modifier.size(style.iconSize),
                                    )
                                    Text(
                                        text = item.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = contentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.icon,
                                            contentDescription = item.label,
                                            tint = contentColor,
                                            modifier = Modifier.size(style.iconSize),
                                        )
                                        if (item.badgeCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = 6.dp, y = (-3).dp)
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(accentColor),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = if (item.badgeCount > 9) "9+" else item.badgeCount.toString(),
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(1.dp))
                                    Text(
                                        text = item.label,
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = contentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    // Inline trailing action when "Separate Navigation Item" is OFF
                    if (showInlineTrailing && trailingAction != null) {
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        val tapScale by animateFloatAsState(
                            targetValue = if (pressed) 0.9f else 1f,
                            animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
                            label = "inlineTrailingScale",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = tapScale
                                    scaleY = tapScale
                                }
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = trailingAction.onClick,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (style == GlasmioNavStyle.HORIZONTAL) {
                                Icon(
                                    imageVector = trailingAction.icon,
                                    contentDescription = trailingAction.label,
                                    tint = accentColor,
                                    modifier = Modifier.size(style.iconSize),
                                )
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = trailingAction.icon,
                                        contentDescription = trailingAction.label,
                                        tint = accentColor,
                                        modifier = Modifier.size(style.iconSize),
                                    )
                                    Spacer(Modifier.height(1.dp))
                                    Text(
                                        text = trailingAction.label,
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = accentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Detached floating circular Liquid Glass action button (Glasmio "Separate Navigation Item")
        if (showDetached && trailingAction != null) {
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.9f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
                label = "detachedScale",
            )
            Box(
                modifier = Modifier
                    .size(barHeight)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .musesGlassSurface(
                        shape = CircleShape,
                        isDark = isDark,
                        accentColor = accentColor,
                        reduceTransparency = reduceTransparency,
                        glassDiffusion = diffusion,
                        quality = glassQuality,
                        cornerRadiusDp = barHeight / 2f,
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = trailingAction.onClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = trailingAction.icon,
                    contentDescription = trailingAction.label,
                    tint = accentColor,
                    modifier = Modifier.size(if (style == GlasmioNavStyle.HORIZONTAL) 20.dp else 23.dp),
                )
            }
        }
    }
}
