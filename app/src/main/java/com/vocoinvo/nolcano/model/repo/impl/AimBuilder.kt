package com.vocoinvo.nolcano.model.repo.impl

import android.net.Uri
import androidx.core.net.toUri

class AimBuilder {
    private var brinID: String = ""
    private var appsIdentif = ""
    private var appsData: MutableMap<String, Any?> = mutableMapOf()
    private var installReferrer = ""
    private var appInstanceId = ""

    fun setBrinID(inputBrinId: String) = apply { this.brinID = inputBrinId }
    fun setAppsIdentif(inputAppsIdentif: String) = apply { this.appsIdentif = inputAppsIdentif }
    fun setInstallReferrer(referrer: String) = apply { this.installReferrer = referrer }
    fun setAppsData(inAppsData: MutableMap<String, Any?>) = apply { this.appsData = inAppsData }
    fun setAppInstanceId(appInstanceId: String) = apply { this.appInstanceId = appInstanceId }

    fun build(domen: String): String {
        val sb = kotlin.text.StringBuilder()
        domen.forEach { sb.append(it) }
        val urlBuilder = sb.toString().toUri()
            .buildUpon()

        urlBuilder.appendQueryParameter(APPSFLYER_ID_KEY, appsIdentif)
        urlBuilder.appendQueryParameter(GAD_ID_KEY, brinID)
        urlBuilder.appendQueryParameter(REFERRER, installReferrer)
        urlBuilder.appendQueryParameter(APP_INSTANCE_ID, appInstanceId)

        appendQueryParamForApps(appsData, urlBuilder)

        return urlBuilder.build().toString()
    }

    private fun appendQueryParamForApps(
        rawAppsData: MutableMap<String, Any?>,
        uriBuilder: Uri.Builder
    ) {
        rawAppsData.forEach { (key, value) ->
            if (value != null && value.toString().isNotEmpty()) {
                uriBuilder.appendQueryParameter(key, value.toString())
            }
        }
    }

    companion object {
        private const val GAD_ID_KEY = "gadid"
        private const val REFERRER = "reffer"
        private const val APPSFLYER_ID_KEY = "appsflyerId"
        private const val APP_INSTANCE_ID = "app_instance_id"
    }
}
