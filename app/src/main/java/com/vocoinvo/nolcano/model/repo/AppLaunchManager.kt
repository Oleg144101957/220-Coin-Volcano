package com.vocoinvo.nolcano.model.repo

interface AppLaunchManager {
    suspend fun desideDestination(
        url: String
    ): String?
}