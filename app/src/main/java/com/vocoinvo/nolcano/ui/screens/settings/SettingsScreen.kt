package com.vocoinvo.nolcano.ui.screens.settings

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vocoinvo.nolcano.R
import com.vocoinvo.nolcano.model.player.MusicPlayer
import com.vocoinvo.nolcano.model.player.SettingsPrefs
import com.vocoinvo.nolcano.navigation.ScreenRoutes
import com.vocoinvo.nolcano.ui.elements.Background
import com.vocoinvo.nolcano.ui.elements.DefaultButton
import com.vocoinvo.nolcano.ui.theme.Dark
import com.vocoinvo.nolcano.ui.theme.DefFont
import com.vocoinvo.nolcano.ui.theme.Light
import com.vocoinvo.nolcano.ui.theme.TextGradient
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    navController: NavController,
    paddingValues: PaddingValues
) {
    val context = LocalContext.current
    val prefs = remember(context) { SettingsPrefs.getInstance(context) }
    val enabled by prefs.musicEnabled.collectAsState()
    val volume by prefs.musicVolume.collectAsState()
    val uriHandler = LocalUriHandler.current
    val sliderState = rememberSliderState(
        value = volume.toFloat(),
        trackRange = 0f..100f
    )

    Box(
        Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Background()
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(0.7f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SoundToggleButton(
                    enabled = enabled,
                    size = 40.dp,
                    iconOn = R.drawable.cv_s_on,
                    iconOff = R.drawable.cv_s_off
                ) {
                    MusicPlayer.setEnabled(context, !enabled)
                }
                Spacer(Modifier.width(8.dp))
                Slider(
                    state = sliderState,
                    onValueChange = { newValue ->
                        sliderState.value = newValue
                        MusicPlayer.setVolume(newValue.toInt())
                    },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                    thumb = {
                        Image(
                            painter = painterResource(R.drawable.cv_1),
                            contentDescription = "Volume",
                            modifier = Modifier.size(24.dp),
                            contentScale = ContentScale.FillBounds
                        )
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.Unspecified,
                        activeTrackColor = Light,
                        inactiveTrackColor = Light,
                        disabledThumbColor = Color.Unspecified,
                        disabledActiveTrackColor = Dark,
                        disabledInactiveTrackColor = Dark
                    )
                )
            }
            Spacer(Modifier.height(256.dp))
            DefaultButton(text = "Back", modifier = Modifier.fillMaxWidth(0.4f)) {
                navController.popBackStack()
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "About us",
                fontSize = 16.sp,
                fontFamily = DefFont,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
                style = TextStyle(TextGradient),
                modifier = Modifier.clickable {
                    navController.navigate(ScreenRoutes.AboutScreen.route)
                }
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Privacy policy",
                fontSize = 16.sp,
                fontFamily = DefFont, fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
                style = TextStyle(TextGradient),
                modifier = Modifier.clickable {
                    uriHandler.openUri("https://sites.google.com/view/coin-volcano1/coinvolcano")
                }
            )
        }
    }
}

@Composable
fun SoundToggleButton(
    enabled: Boolean,
    size: Dp,
    iconOn: Int,
    iconOff: Int,
    onToggle: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }

    // Animate scale and rotation
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }

    // Animate the switch when enabled changes
    LaunchedEffect(enabled) {
        scope.launch {
            rotation.snapTo(if (enabled) -8f else 8f)
            rotation.animateTo(0f, spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.55f))
        }
        scope.launch {
            scale.snapTo(0.92f)
            scale.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.55f))
        }
    }

    Image(
        painter = painterResource(if (enabled) iconOn else iconOff),
        contentDescription = "Sound",
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = rotation.value
            }
            .clickable(
                interactionSource = interaction,
                indication = null
            ) {
                // Press animation: quick downward motion, then bounce
                scope.launch {
                    scale.animateTo(0.88f, tween(80, easing = FastOutSlowInEasing))
                    scale.animateTo(
                        1f,
                        spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.55f)
                    )
                }
                onToggle()
            },
        contentScale = ContentScale.Fit
    )
}
