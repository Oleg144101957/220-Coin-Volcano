package com.vocoinvo.nolcano.model.repo

interface GaidRepository {

    suspend fun getGaid():String

}