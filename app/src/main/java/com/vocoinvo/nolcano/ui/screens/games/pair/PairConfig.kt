package com.vocoinvo.nolcano.ui.screens.games.pair

import com.vocoinvo.nolcano.ui.screens.campaign.BonusDefinition
import com.vocoinvo.nolcano.ui.screens.campaign.CampaignDefinition
import com.vocoinvo.nolcano.ui.screens.campaign.LevelDefinition

data class PairLevel(
    val number: Int,
    val pairs: Int,
    val columns: Int,
    val seconds: Int,
    val maxMistakes: Int?,
    val preview: Float,
)

object PairConfig {
    val levels =
        (1..30).map { n ->
            val pairs = (4 + (n - 1) / 3).coerceAtMost(12)
            PairLevel(
                n,
                pairs,
                if (pairs <= 6) 3 else 4,
                35 + pairs * 8 - (n - 1) % 3 * 4,
                if (n % 5 == 0) pairs + 6 else null,
                if (n <= 5) 1.8f else if (n % 3 == 0) 0f else 1.1f,
            )
        }
    val campaign =
        CampaignDefinition(
            "pair",
            levels.map {
                LevelDefinition(
                    it.number,
                    "Pairs ${it.number}",
                    "Find ${it.pairs} pairs in ${it.seconds} s" +
                            (it.maxMistakes?.let { m -> " · fewer than $m mismatches" } ?: "") +
                            ". Bonus goal: no more than ${it.pairs / 2} mistakes without assistance.",
                    22 + it.number / 5 * 5,
                )
            },
            listOf(
                BonusDefinition("pair", "Instant pair", "Finds and removes one matching pair from the board.", 24),
                BonusDefinition(
                    "peek",
                    "Preview",
                    "Shows all remaining cards for two seconds without using time.",
                    18,
                ),
                BonusDefinition("time", "Extra time", "Adds 15 seconds.", 14),
            ),
        )
}
