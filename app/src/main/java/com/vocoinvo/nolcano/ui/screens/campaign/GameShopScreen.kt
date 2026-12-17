package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vocoinvo.nolcano.ui.theme.Dark
import com.vocoinvo.nolcano.ui.theme.WindowGold
import com.vocoinvo.nolcano.ui.theme.WindowInk

@Composable
fun GameShopScreen(
    definition: CampaignDefinition,
    progress: GameProgress,
    busy: Boolean,
    buy: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(definition.bonuses, key = { it.id }) { bonus ->
            val count = progress.inventory[bonus.id] ?: 0
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, Dark, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WindowText(bonus.title, size = 22, color = WindowInk)
                WindowText(bonus.description, size = 16)
                WindowText(
                    if (bonus.permanent) "Upgrade: $count/${bonus.limit()}"
                    else "In stock: $count/${bonus.limit()}",
                    size = 14,
                    color = WindowGold,
                )
                WindowAction(
                    if (count >= bonus.limit()) "Maxed out" else "Buy · ${bonus.cost(count)} Coins",
                    enabled = !busy && ShopManager.canBuy(progress, bonus),
                ) {
                    buy(bonus.id)
                }
            }
        }
    }
}
