package com.vocoinvo.nolcano.model.repo

interface InstallReferrer {

    suspend fun fetchReferrer(): String?
}
