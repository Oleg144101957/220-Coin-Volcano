package com.vocoinvo.nolcano.model.repo.impl

import android.app.Activity
import android.content.Context
import android.util.Log
import com.appsflyer.AppsFlyerLib
import com.appsflyer.share.AppsFlyerConversionListener
import com.vocoinvo.nolcano.model.repo.AppsRepository
import com.vocoinvo.nolcano.util.SplashActivityProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val activityProvider: SplashActivityProvider
) : AppsRepository {

    private val initializationMutex = Mutex()
    private var initializedKey: String? = null
    private var firstConversion: CompletableDeferred<MutableMap<String, Any?>>? = null

    override suspend fun provideFlyer(appsDevKey: String): MutableMap<String, Any?> {
        val result = initializationMutex.withLock {
            val existing = firstConversion
            if (existing != null) {
                check(initializedKey == appsDevKey) {
                    "AppsFlyer has already been initialized with a different dev key"
                }
                return@withLock existing
            }

            require(appsDevKey.isNotBlank()) { "AppsFlyer dev key is empty" }

            val activity = activityProvider.awaitActivity()
            val pending = CompletableDeferred<MutableMap<String, Any?>>()
            initializedKey = appsDevKey
            firstConversion = pending

            try {
                initializeSdk(appsDevKey, activity, pending)
            } catch (error: Exception) {
                pending.completeExceptionally(error)
            }

            pending
        }

        return result.await().toMutableMap()
    }

    private fun initializeSdk(
        appsDevKey: String,
        activity: Activity,
        result: CompletableDeferred<MutableMap<String, Any?>>
    ) {
        val appsFlyer = AppsFlyerLib.getInstance()
        val listener = object : AppsFlyerConversionListener {
            override fun onConversionDataSuccess(data: MutableMap<String, Any?>) {
                if (result.complete(data.toMutableMap())) {
                    Log.d(TAG, "AppsFlyer conversion received")
                }
            }

            override fun onConversionDataFail(error: String?) {
                // Preserve the failure payload expected by the existing AimBuilder.
                val fallback = mutableMapOf<String, Any?>("onConversionDataFail" to "null")
                if (result.complete(fallback)) {
                    Log.w(TAG, "AppsFlyer conversion failed: $error")
                }
            }
        }

        appsFlyer.setDebugLog(true)
        Log.d(TAG, "AppsFlyer init with Activity: ${activity.javaClass.simpleName}")

        appsFlyer.init(appsDevKey, listener, activity)
        appsFlyer.registerSessionReadyListener {
            Log.d(TAG, "AppsFlyer session ready")
            appsFlyer.start()
        }
    }

    override suspend fun provideDIUU(): String =
        AppsFlyerLib.getInstance().getAppsFlyerUID(context).orEmpty()

    private companion object {
        const val TAG = "SplashDebug"
    }
}
