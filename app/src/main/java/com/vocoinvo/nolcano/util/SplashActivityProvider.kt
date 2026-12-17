package com.vocoinvo.nolcano.util

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SplashActivityProvider @Inject constructor() {

    private val activityReference = MutableStateFlow<WeakReference<Activity>?>(null)

    fun attach(activity: Activity) {
        activityReference.value = WeakReference(activity)
    }

    fun detach(activity: Activity) {
        activityReference.update { reference ->
            if (reference?.get() === activity) null else reference
        }
    }

    suspend fun awaitActivity(): Activity = activityReference
        .map { reference ->
            reference?.get()?.takeUnless { it.isFinishing || it.isDestroyed }
        }
        .filterNotNull()
        .first()
}
