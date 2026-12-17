package com.vocoinvo.nolcano.ui.elements

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocoinvo.nolcano.R
import com.vocoinvo.nolcano.ui.theme.DefFont
import com.vocoinvo.nolcano.ui.theme.TextGradient
import kotlinx.coroutines.launch

@Composable
fun DefaultButton(
    modifier: Modifier = Modifier,
    text: String,
    textSize: TextUnit = 32.sp,
    imageRes: Int = R.drawable.cv_btn,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed = interaction.collectIsPressedAsState().value
    val scope = rememberCoroutineScope()

    // Animated parameters
    val scale = remember { Animatable(1f) }
    val tiltX = remember { Animatable(0f) } // Subtle 3D tilt
    val tiltY = remember { Animatable(0f) }
    val highlight = remember { Animatable(0f) } // 0..1 highlight intensity

    LaunchedEffect(pressed, enabled) {
        if (!enabled) {
            scale.snapTo(1f)
            tiltX.snapTo(0f)
            tiltY.snapTo(0f)
            highlight.snapTo(0f)
            return@LaunchedEffect
        }

        if (pressed) {
            // Press: depress quickly
            scope.launch { scale.animateTo(0.94f, tween(90, easing = FastOutSlowInEasing)) }
            scope.launch { tiltX.animateTo(-6f, tween(120, easing = FastOutSlowInEasing)) }
            scope.launch { tiltY.animateTo(5f, tween(120, easing = FastOutSlowInEasing)) }
            scope.launch { highlight.animateTo(1f, tween(110, easing = FastOutSlowInEasing)) }
        } else {
            // Release: gently bounce back
            scope.launch {
                scale.animateTo(
                    1f,
                    spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.62f)
                )
            }
            scope.launch {
                tiltX.animateTo(0f, spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.75f))
            }
            scope.launch {
                tiltY.animateTo(0f, spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.75f))
            }
            scope.launch { highlight.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth(0.8f)
            .graphicsLayer {
                // Premium press effect
                scaleX = scale.value
                scaleY = scale.value
                rotationX = tiltX.value
                rotationY = tiltY.value
                // Slight 3D perspective
                cameraDistance = 24f * density
                alpha = if (enabled) 1f else 0.55f
            }
            // Use clickable with interactionSource to observe the pressed state
            .then(
                Modifier
                    .run {
                        clickable(
                            interactionSource = interaction,
                            indication = null, // No ripple
                            enabled = enabled,
                            onClick = onClick
                        )
                    }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = imageRes.toString(),
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )

        // Soft glossy highlight over the button
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = 0.22f * highlight.value }
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.20f)
                            )
                        )
                    )
                }
        )

        Text(
            text = text,
            textAlign = TextAlign.Center,
            style = TextStyle(
                brush = TextGradient,
                fontSize = textSize,
                fontFamily = DefFont,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.graphicsLayer {
                // Text bounces slightly and becomes sharper when pressed
                val t = highlight.value
                translationY = (-1.5f * t)
                scaleX = 1f + 0.02f * t
                scaleY = 1f + 0.02f * t
            }
        )
    }
}

@Composable
fun DefaultImageButton(
    modifier: Modifier = Modifier,
    imageRes: Int = R.drawable.cv_back,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed = interaction.collectIsPressedAsState().value
    val scope = rememberCoroutineScope()

    // Animated parameters
    val scale = remember { Animatable(1f) }
    val tiltX = remember { Animatable(0f) } // Subtle 3D tilt
    val tiltY = remember { Animatable(0f) }
    val highlight = remember { Animatable(0f) } // 0..1 highlight intensity

    LaunchedEffect(pressed, enabled) {
        if (!enabled) {
            scale.snapTo(1f)
            tiltX.snapTo(0f)
            tiltY.snapTo(0f)
            highlight.snapTo(0f)
            return@LaunchedEffect
        }

        if (pressed) {
            // Press: depress quickly
            scope.launch { scale.animateTo(0.94f, tween(90, easing = FastOutSlowInEasing)) }
            scope.launch { tiltX.animateTo(-6f, tween(120, easing = FastOutSlowInEasing)) }
            scope.launch { tiltY.animateTo(5f, tween(120, easing = FastOutSlowInEasing)) }
            scope.launch { highlight.animateTo(1f, tween(110, easing = FastOutSlowInEasing)) }
        } else {
            // Release: gently bounce back
            scope.launch {
                scale.animateTo(
                    1f,
                    spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.62f)
                )
            }
            scope.launch {
                tiltX.animateTo(0f, spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.75f))
            }
            scope.launch {
                tiltY.animateTo(0f, spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.75f))
            }
            scope.launch { highlight.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) }
        }
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                // Premium press effect
                scaleX = scale.value
                scaleY = scale.value
                rotationX = tiltX.value
                rotationY = tiltY.value
                // Slight 3D perspective
                cameraDistance = 24f * density
                alpha = if (enabled) 1f else 0.55f
            }
            // Use clickable with interactionSource to observe the pressed state
            .then(
                Modifier
                    .run {
                        clickable(
                            interactionSource = interaction,
                            indication = null, // No ripple
                            enabled = enabled,
                            onClick = onClick
                        )
                    }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = imageRes.toString(),
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )

        // Soft glossy highlight over the button
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = 0.22f * highlight.value }
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.20f)
                            )
                        )
                    )
                }
        )
    }
}
