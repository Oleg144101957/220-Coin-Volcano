package com.vocoinvo.nolcano.model.repo

interface AppsRepository {
    suspend fun provideFlyer(appsDevKey: String): MutableMap<String, Any?>
    suspend fun provideDIUU(): String
}