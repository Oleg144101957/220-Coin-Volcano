package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vocoinvo.nolcano.ui.theme.Dark
import com.vocoinvo.nolcano.ui.theme.Light

internal data class GameChromeSpace(val width: Dp = 76.dp, val height: Dp = 80.dp)

internal val LocalGameChromeSpace = staticCompositionLocalOf { GameChromeSpace() }

@Composable
fun GameHud(
    modifier: Modifier = Modifier,
    insets: Boolean = true,
    reserveChrome: Boolean = true,
    stats: @Composable FlowRowScope.() -> Unit = {},
    bonuses: @Composable FlowRowScope.() -> Unit = {},
) {
    val chrome = LocalGameChromeSpace.current
    Column(
        modifier
            .fillMaxWidth()
            .then(
                if (insets)
                    Modifier.windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                        )
                    )
                else Modifier
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(end = if (reserveChrome) chrome.width + 8.dp else 0.dp)
                .heightIn(min = if (reserveChrome) chrome.height + 8.dp else 0.dp)
        ) {
            FlowRow(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterStart)
                    .testTag("game_hud_stats"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                content = stats,
            )
        }
        FlowRow(
            Modifier
                .fillMaxWidth()
                .testTag("game_hud_bonuses"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = bonuses,
        )
    }
}

@Composable
fun HudStat(label: String, value: String, icon: Int? = null, minWidth: Dp = 72.dp) {
    Column(
        Modifier
            .widthIn(min = minWidth, max = 144.dp)
            .heightIn(min = 48.dp)
            .background(Dark, RoundedCornerShape(13.dp))
            .border(1.dp, Light, RoundedCornerShape(13.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("hud_stat_$label"),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        WindowText(label, size = 12)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) Image(painterResource(icon), null, Modifier.size(20.dp))
            WindowText(value, size = 20)
        }
    }
}
