package com.vocoinvo.nolcano.model.repo

import com.vocoinvo.nolcano.ui.screens.campaign.GameProgress
import kotlinx.coroutines.flow.Flow

interface GameProgressRepository {
    fun observe(gameId: String): Flow<GameProgress>
    suspend fun update(gameId: String, transform: (GameProgress) -> GameProgress): GameProgress
}
