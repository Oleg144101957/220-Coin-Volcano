package com.vocoinvo.nolcano.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.vocoinvo.nolcano.R
import com.vocoinvo.nolcano.ui.elements.Background
import com.vocoinvo.nolcano.ui.elements.DefaultButton
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    paddingValues: PaddingValues,
    onGameScreen: () -> Unit,
    onGameScreen2: () -> Unit,
    onSettingsScreen: () -> Unit
) {
    BackHandler {}

    // Контейнер меню
    val menuOffsetY = remember { Animatable(520f) }  // dp
    val menuAlpha = remember { Animatable(0f) }
    val menuScale = remember { Animatable(0.94f) }

    LaunchedEffect(Unit) {
        // Въезд меню: чуть перелетели и вернулись (overshoot)
        launch {
            menuAlpha.animateTo(
                1f,
                tween(700, easing = LinearOutSlowInEasing)
            )
        }

        launch {
            menuScale.animateTo(
                1f,
                spring(
                    stiffness = 110f,
                    dampingRatio = 0.88f
                )
            )
        }

        launch {
            menuOffsetY.animateTo(
                targetValue = -14f,
                animationSpec = tween(
                    durationMillis = 1000,
                    easing = LinearOutSlowInEasing
                )
            )
            menuOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    stiffness = 100f,
                    dampingRatio = 0.9f
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Background(R.drawable.cv_bg_l)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = menuOffsetY.value.dp)
                .graphicsLayer {
                    alpha = menuAlpha.value
                    scaleX = menuScale.value
                    scaleY = menuScale.value
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DefaultButton(text = "THREE IN ROW") {
                    onGameScreen()
                }
                Spacer(Modifier.height(32.dp))
                DefaultButton(text = "FIND THE PAIR") {
                    onGameScreen2()
                }
                Spacer(Modifier.height(32.dp))
                DefaultButton(text = "SETTINGS") {
                    onSettingsScreen()
                }
            }
        }
    }
}
