package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vocoinvo.nolcano.R
import com.vocoinvo.nolcano.ui.elements.BoardBackground
import com.vocoinvo.nolcano.ui.elements.DefaultButton
import com.vocoinvo.nolcano.ui.theme.Dark
import com.vocoinvo.nolcano.ui.theme.DefFont
import com.vocoinvo.nolcano.ui.theme.Light
import com.vocoinvo.nolcano.ui.theme.TextGradient
import com.vocoinvo.nolcano.ui.theme.WindowGold
import com.vocoinvo.nolcano.ui.theme.WindowInk

@Composable
internal fun CampaignWindow(
    title: String,
    busy: Boolean,
    back: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = { if (!busy) back() },
        properties =
            DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        val dialogView = androidx.compose.ui.platform.LocalView.current
        DisposableEffect(dialogView) {
            (dialogView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { window ->
                androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                    .apply {
                        isAppearanceLightStatusBars = false
                        isAppearanceLightNavigationBars = false
                    }
            }
            onDispose {}
        }
        val entrance = remember(title) { Animatable(.96f) }
        LaunchedEffect(title) {
            entrance.animateTo(1f, spring(dampingRatio = .8f, stiffness = 450f))
        }
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            val panelHeight = maxHeight
            Box(
                Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = entrance.value
                        scaleY = entrance.value
                        alpha = (.85f + (entrance.value - .96f) * 3.75f).coerceIn(.85f, 1f)
                    }
                    .testTag("campaign_window")
            ) {
                Box(
                    Modifier
                        .padding(top = 22.dp, bottom = 22.dp)
                        .heightIn(max = (panelHeight - 44.dp).coerceAtLeast(120.dp))
                ) {
                    BoardBackground(Modifier.matchParentSize())
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 56.dp, bottom = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = content,
                    )
                }
                Box(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(.78f)
                        .height(68.dp)
                ) {
                    Image(
                        painterResource(R.drawable.cv_btn),
                        null,
                        Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds,
                    )
                    WindowText(
                        title.uppercase(),
                        Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 16.dp),
                        24,
                        WindowInk,
                    )
                }
                WindowAction(
                    "Back",
                    Modifier
                        .align(Alignment.BottomCenter)
                        .width(132.dp),
                    !busy,
                    back,
                )
            }
        }
    }
}

@Composable
internal fun WindowText(
    text: String,
    modifier: Modifier = Modifier,
    size: Int = 16,
    color: Brush = TextGradient,
) {
    Text(
        text,
        modifier,
        style =
            TextStyle(
                color,
                fontSize = size.sp,
                fontFamily = DefFont,
                textAlign = TextAlign.Center,
            ),
    )
}

@Composable
internal fun WindowAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    action: () -> Unit,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        DefaultButton(
            modifier = Modifier
                .widthIn(max = 240.dp)
                .heightIn(min = 50.dp),
            text = text,
            textSize = 20.sp,
            enabled = enabled,
            onClick = action,
        )
    }
}

@Composable
internal fun CoinBalance(coins: Long, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Dark)
            .border(1.dp, Light, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(painterResource(R.drawable.cv_coin), "Coins", Modifier.size(22.dp))
        WindowText("$coins", size = 20, color = WindowGold)
    }
}
