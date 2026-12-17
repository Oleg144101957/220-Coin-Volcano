package com.vocoinvo.nolcano.ui.elements

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocoinvo.nolcano.R
import com.vocoinvo.nolcano.util.lockOrientation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PredictionBall(
    animationStyle: AnimationStyle = AnimationStyle.Rotate
) {
    val context = LocalContext.current
    val activity = context as? Activity
    activity?.lockOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

    val luckPhrases = listOf(
        "Fortune is gently favouring you today!",
        "This day carries delightful surprises just for you.",
        "Your inner light is shining brighter than ever.",
        "Luck is quietly walking beside you.",
        "A pleasant turn of events is coming your way.",
        "Everything is aligning beautifully for you.",
        "You're riding a wave of good fortune.",
        "An unexpected blessing is waiting to unfold.",
        "The universe is subtly rooting for you.",
        "Positive energy is wrapping around you today.",
        "Opportunities are glowing along your path.",
        "A quiet miracle is preparing to appear.",
        "Trust it — this day belongs to you.",
        "Even the stars are watching your story unfold.",
        "Your energy is drawing wonderful things closer.",
        "Fate has something lovely planned for you.",
        "Happiness will find you at the perfect moment.",
        "Your smile unlocks today's good fortune.",
        "Good news is travelling gently toward you.",
        "There’s more magic in this day than meets the eye.",
        "Each step you take moves you toward something radiant.",
        "Today whispers promises of something special.",
        "A spark of luck is dancing around you.",
        "Your moment to shine is closer than you think.",
        "Small wonders are lining up for you.",
        "The best surprises often arrive quietly.",
        "A golden opportunity is softly knocking.",
        "Your courage is attracting bright outcomes.",
        "Even ordinary moments will feel magical today.",
        "Something you've wished for is gaining momentum.",
        "Good fortune is weaving through your day.",
        "Your optimism is shaping beautiful results.",
        "The universe is adjusting in your favour.",
        "A happy coincidence is on its way.",
        "You’re exactly where you need to be.",
        "Today is unfolding in your favour.",
        "Bright possibilities are circling you.",
        "The energy around you feels wonderfully aligned.",
        "A joyful breakthrough is closer than it seems.",
        "What feels small today may turn out remarkable.",
        "Your path is glowing with promise.",
        "A fresh start is gently forming.",
        "The day ahead carries a pleasant surprise.",
        "You are stepping into something wonderful.",
        "The stars have left a little extra sparkle for you.",
        "Good things are quietly taking shape."
    )

    var currentPhrase by remember { mutableStateOf("") }
    var isSpinning by remember { mutableStateOf(true) }
    var spinId by remember { mutableIntStateOf(0) }

    val scope = rememberCoroutineScope()

    // Main animated parameters
    val rotation = remember { Animatable(0f) }      // deg
    val shake = remember { Animatable(0f) }         // deg
    val scale = remember { Animatable(1f) }         // 1..1.08
    val tiltX = remember { Animatable(0f) }         // deg (3D tilt)
    val tiltY = remember { Animatable(0f) }         // deg

    // Text animation
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(8f) }   // dp (bottom to top)
    val textScale = remember { Animatable(0.98f) }

    // Idle animation: breathing and gentle swaying
    val idleTransition = rememberInfiniteTransition(label = "idle")
    val idleScale by idleTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idleScale"
    )
    val idleWobble by idleTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idleWobble"
    )

    fun resetTextAnim() {
        scope.launch { textAlpha.snapTo(0f) }
        scope.launch { textOffsetY.snapTo(8f) }
        scope.launch { textScale.snapTo(0.98f) }
    }

    suspend fun showTextAnim() {
        kotlinx.coroutines.coroutineScope {
            launch {
                textAlpha.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
            }
            launch {
                textOffsetY.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
            }
            launch {
                textScale.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
            }
        }
    }

    LaunchedEffect(Unit) {
        // First run: 1 second of magic, followed by text
        delay(1000.milliseconds)
        currentPhrase = luckPhrases.random()
        isSpinning = false
        resetTextAnim()
        showTextAnim()

        // Gently restore the baseline
        scale.animateTo(1f, spring(stiffness = Spring.StiffnessLow))
        shake.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
        tiltX.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
        tiltY.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
    }

    LaunchedEffect(spinId) {
        if (spinId == 0) return@LaunchedEffect

        isSpinning = true
        currentPhrase = ""
        resetTextAnim()

        // Stop any unfinished animation defensively
        rotation.stop()
        shake.stop()
        scale.stop()
        tiltX.stop()
        tiltY.stop()

        // pickup
        launch { scale.animateTo(1.06f, tween(140, easing = FastOutSlowInEasing)) }
        launch { tiltX.animateTo(-6f, tween(160, easing = FastOutSlowInEasing)) }
        launch { tiltY.animateTo(5f, tween(160, easing = FastOutSlowInEasing)) }

        when (animationStyle) {
            AnimationStyle.Rotate -> {
                val start = rotation.value
                val spins = 2 + Random.nextInt(0, 2) // 2..3
                val extra = Random.nextInt(20, 90).toFloat()
                val end = start + spins * 360f + extra

                rotation.animateTo(end, tween(900, easing = FastOutSlowInEasing))
                rotation.animateTo(end - 14f, tween(110, easing = FastOutSlowInEasing))
                rotation.animateTo(end, tween(140, easing = FastOutSlowInEasing))

                // Normalize
                rotation.snapTo(rotation.value % 360f)
            }

            AnimationStyle.Shake -> {
                val durationMs = 900
                val steps = durationMs / 16
                val maxAmp = 18f
                val freq = 10f
                val decay = 3.2f

                repeat(steps) { s ->
                    val t = s / steps.toFloat()
                    val amp = maxAmp * exp(-decay * t)
                    val angle = amp * sin((2f * PI.toFloat()) * freq * t)
                    shake.snapTo(angle)
                    delay(16.milliseconds)
                }
                shake.snapTo(0f)
            }
        }

        // release
        launch { scale.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow)) }
        launch { tiltX.animateTo(0f, spring(stiffness = Spring.StiffnessLow)) }
        launch { tiltY.animateTo(0f, spring(stiffness = Spring.StiffnessLow)) }

        delay(120.milliseconds)
        currentPhrase = luckPhrases.random()
        isSpinning = false
        showTextAnim()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth(0.6f)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.cv_1),
            contentDescription = "Magic Ball",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val baseAngle = rotation.value
                    val wobble = if (isSpinning) 0f else idleWobble

                    rotationZ = baseAngle + wobble + shake.value

                    // 3D tilt creates a sense of depth
                    rotationX = tiltX.value + (if (isSpinning) 0f else idleWobble * 0.25f)
                    rotationY = tiltY.value + (if (isSpinning) 0f else idleWobble * -0.25f)

                    // Scale during spinning; breathing animation while idle
                    val idle = if (isSpinning) 1f else idleScale
                    scaleX = scale.value * idle
                    scaleY = scale.value * idle
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isSpinning
                ) { spinId++ },
            contentScale = ContentScale.FillBounds
        )

        if (currentPhrase.isNotEmpty()) {
            Text(
                text = currentPhrase,
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(24.dp)
                    .graphicsLayer {
                        alpha = textAlpha.value
                        translationY = textOffsetY.value.dp.toPx()
                        scaleX = textScale.value
                        scaleY = textScale.value
                    },
                style = TextStyle(
                    color = Color.White,
                    shadow = Shadow(blurRadius = 16f, color = Color.Black)
                )
            )
        }
    }
}

enum class AnimationStyle { Rotate, Shake }
