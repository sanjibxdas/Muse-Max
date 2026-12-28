package org.museswitcher.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.museswitcher.android.R

/**
 * Fast, non-blocking app opening animation (~620ms total).
 * Animates the MUSES logo with a snappy spring scale-in and subtle glow ring,
 * then smoothly fades out into the already-loaded main screen.
 */
@Composable
fun LaunchSplashOverlay(
    onFinished: () -> Unit,
) {
    val logoScale = remember { Animatable(0.72f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringScale = remember { Animatable(0.8f) }
    val ringAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(14f) }
    val overlayAlpha = remember { Animatable(1f) }
    val overlayScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Instant snappy entrance (0ms - 320ms)
        launch {
            logoAlpha.animateTo(1f, tween(durationMillis = 150, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.62f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
        launch {
            ringAlpha.animateTo(0.45f, tween(durationMillis = 180, easing = FastOutSlowInEasing))
            ringAlpha.animateTo(0f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
        }
        launch {
            ringScale.animateTo(1.55f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(80L)
            titleAlpha.animateTo(1f, tween(durationMillis = 180, easing = FastOutSlowInEasing))
        }
        launch {
            delay(80L)
            titleOffsetY.animateTo(0f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        }

        // Brief settle so the logo reads clearly without slowing app entry
        delay(440L)

        // Phase 2: Fast zoom-fade exit (440ms - 620ms)
        val exitFade = launch {
            overlayAlpha.animateTo(0f, tween(durationMillis = 180, easing = FastOutLinearInEasing))
        }
        val exitZoom = launch {
            overlayScale.animateTo(1.06f, tween(durationMillis = 180, easing = FastOutLinearInEasing))
        }
        exitFade.join()
        exitZoom.join()
        onFinished()
    }

    val primary = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bg,
                        bg.copy(alpha = 0.98f),
                        primary.copy(alpha = 0.06f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = overlayScale.value
                scaleY = overlayScale.value
            },
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Subtle expanding accent ring pulse
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .graphicsLayer {
                            scaleX = ringScale.value
                            scaleY = ringScale.value
                            alpha = ringAlpha.value
                        }
                        .border(
                            width = 2.dp,
                            color = primary,
                            shape = CircleShape,
                        ),
                )

                // Animated logo card
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = primary.copy(alpha = 0.25f),
                            spotColor = primary.copy(alpha = 0.25f),
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = 0.8.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(24.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.mipmap.ic_launcher_foreground),
                        contentDescription = "MUSES",
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = 1.55f, scaleY = 1.55f),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "MUSES",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffsetY.value
                },
            )
        }
    }
}
