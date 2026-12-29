package com.vocoinvo.nolcano.model.repo.impl

import android.util.Log
import com.vocoinvo.nolcano.model.repo.AppLaunchManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

class AppLaunchManagerImpl @Inject constructor() : AppLaunchManager {
    override suspend fun desideDestination(url: String): String? {
        return try {
            withContext(Dispatchers.IO) {
                val finalUrl = getFinalUrl(url)
                Log.v("123123", "final url launcher:$finalUrl")
                finalUrl
            }
        } catch (e: Exception) {
            Log.v("123123", "response error: $e")
            null
        }
    }

    private fun getFinalUrl(url: String): String? {
        return try {
            val client = OkHttpClient.Builder()
                .followRedirects(false)
                .followSslRedirects(false)
                .build()
            var finalUrl: String?

            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            val response = client.newCall(request).execute()
            val body = response.body.string()
            if (body == BODY_KEY) {
                finalUrl = null
                response.close()
            } else {
                finalUrl = url
            }

            finalUrl
        } catch (e: Exception) {
            Log.e("123123", e.message.toString())
            null
        }
    }

    companion object {
        private const val BODY_KEY = "Android"
    }
}
