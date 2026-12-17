package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vocoinvo.nolcano.ui.theme.WindowGold
import com.vocoinvo.nolcano.ui.theme.WindowInk

@Composable
fun GameResultScreen(
    receipt: RewardReceipt,
    next: (() -> Unit)?,
    retry: () -> Unit,
    levels: () -> Unit,
    busy: Boolean,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        WindowText(
            if (receipt.outcome.won) "Level complete!" else "Try again",
            size = 24,
            color = WindowInk,
        )
        if (receipt.outcome.won)
            WindowText(
                "★"
                    .repeat(
                        1 +
                                (if (receipt.outcome.perfect) 1 else 0) +
                                (if (receipt.outcome.challenge) 1 else 0)
                    ),
                size = 40,
                color = WindowGold,
            )
        WindowText("Score: ${receipt.outcome.score}", size = 22)
        WindowText(
            "Earned: ${receipt.coins} Coins",
            size = 18,
            color = WindowGold
        )
        if (next != null) WindowAction("Next level", enabled = !busy, action = next)
        WindowAction("Retry", enabled = !busy, action = retry)
        WindowAction("Back to levels", enabled = !busy, action = levels)
    }
}
