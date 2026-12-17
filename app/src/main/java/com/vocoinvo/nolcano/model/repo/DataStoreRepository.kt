package com.vocoinvo.nolcano.model.repo

interface DataStoreRepository {

    fun saveUrl(newGoalToSave: String)
    fun getUrl(): String
    fun saveAdb(adb: Boolean)
    fun getAdb(): Boolean?
    fun showReview(show: Boolean)
    fun isShowedReview(): Boolean

}