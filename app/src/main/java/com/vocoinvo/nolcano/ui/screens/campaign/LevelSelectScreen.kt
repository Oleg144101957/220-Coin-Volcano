package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.vocoinvo.nolcano.ui.theme.Dark
import com.vocoinvo.nolcano.ui.theme.Light

@Composable
fun LevelSelectScreen(
    definition: CampaignDefinition,
    progress: GameProgress,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    val unlocked = LevelManager.unlocked(progress, definition.levels.size)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(84.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(definition.levels, key = { it.number }) { level ->
            val locked = level.number > unlocked
            val stars = progress.levels[level.number]?.stars ?: 0
            Column(
                Modifier
                    .aspectRatio(.92f)
                    .border(
                        if (level.number == unlocked) 2.dp else 1.dp,
                        if (locked) Dark
                        else if (level.number == unlocked) Light else Dark,
                        RoundedCornerShape(14.dp),
                    )
                    .clickable(enabled = enabled && !locked, role = Role.Button) {
                        onSelect(level.number)
                    }
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                WindowText(
                    if (locked) "Locked ${level.number}" else "${level.number}",
                    size = if (locked) 14 else 28,
                )
                WindowText(
                    if (stars > 0) "★".repeat(stars) + "☆".repeat(3 - stars)
                    else if (!locked) "☆☆☆" else "—",
                    size = 16,
                )
            }
        }
    }
}
