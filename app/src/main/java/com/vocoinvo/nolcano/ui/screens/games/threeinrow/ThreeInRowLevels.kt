package com.vocoinvo.nolcano.ui.screens.games.threeinrow

import com.vocoinvo.nolcano.ui.screens.campaign.BonusDefinition
import com.vocoinvo.nolcano.ui.screens.campaign.CampaignDefinition
import com.vocoinvo.nolcano.ui.screens.campaign.LevelDefinition

data class MatchLevel(
    val number: Int,
    val size: Int,
    val types: Int,
    val target: Int,
    val moves: Int,
    val color: ThreeInRowElementType?,
    val colorCount: Int,
    val ice: Int,
)

object ThreeInRowLevels {
    val levels =
        (1..30).map { n ->
            MatchLevel(
                n,
                if (n <= 10) 6 else 7,
                if (n <= 8) 4 else if (n <= 20) 5 else 6,
                100 + n * 12,
                22 + n / 3,
                if (n % 3 != 1)
                    ThreeInRowElementType.entries[n % (if (n <= 8) 4 else if (n <= 20) 5 else 6)]
                else null,
                6 + n / 4,
                if (n >= 16) 2 + n / 6 else 0,
            )
        }
    val campaign =
        CampaignDefinition(
            "threeinrow",
            levels.map {
                LevelDefinition(
                    it.number,
                    "Matches ${it.number}",
                    "${it.target} points in ${it.moves} moves" +
                            (it.color?.let { c -> " · collect ${it.colorCount} ${c.name}" } ?: "") +
                            (if (it.ice > 0) " · break ${it.ice} ice shells" else "") +
                            ". Match 4 to create a line clear, 5 for a bomb; tap a powered gem.",
                    25 + it.number / 5 * 6,
                )
            },
            listOf(
                BonusDefinition(
                    "hammer",
                    "Hammer",
                    "Destroys the selected gem, ice or power without using a move.",
                    20,
                ),
                BonusDefinition(
                    "shuffle",
                    "Shuffle",
                    "Shuffles the board and guarantees a legal move.",
                    15,
                ),
                BonusDefinition("moves", "Extra moves", "Adds five moves.", 22),
            ),
        )
}
