package com.vocoinvo.nolcano.model.repo.impl

import com.vocoinvo.nolcano.model.repo.ModerationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor

class ModerationRepositoryImpl : ModerationRepository {

    private val logging = HttpLoggingInterceptor()
    private val client = OkHttpClient
        .Builder()
        .addInterceptor(logging)
        .build()

    private val requestForBaseUrl = Request.Builder()
        .url("https://api.cloudflare.com/client/v4/accounts/$ACCOUNT_ID/workers/scripts/$WORKER_NAME")
        .get()
        .addHeader("X-Auth-Email", EMAIL)
        .addHeader("X-Auth-Key", AUTH_KEY)
        .addHeader("Content-Type", "application/json")
        .build()

    override suspend fun getModerationState(): List<String> = withContext(Dispatchers.IO) {

        logging.setLevel(HttpLoggingInterceptor.Level.BODY)

        client.newCall(requestForBaseUrl).execute().use { response ->

            val responseString = response.body.string()

            val regex = Regex("1dddXxx(.*?)1dddXxx")

            val matches = regex.findAll(responseString)

            matches.map { it.groupValues[1] }.toList()
        }
    }

    companion object {
        private const val ACCOUNT_ID = "c991000476f5ab5d2cbeae71821ee319"
        private const val WORKER_NAME = "220coinvolcano"
        private const val EMAIL = "miho19870116@gmail.com"
        private const val AUTH_KEY = "cfk_kHIrcJI3msKYBAYM9vlDowW0A82jztq98o21f4EV5c1cbfdf"
    }
}