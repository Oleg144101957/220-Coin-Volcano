package com.vocoinvo.nolcano.model.repo

interface ModerationRepository {
    suspend fun getModerationState(): List<String>
}
