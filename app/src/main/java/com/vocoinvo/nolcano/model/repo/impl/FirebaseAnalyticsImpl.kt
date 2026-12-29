package com.vocoinvo.nolcano.model.repo.impl

import android.content.Context
import android.util.Log
import com.vocoinvo.nolcano.model.repo.CustomFirebaseAnalytics
import com.google.firebase.analytics.FirebaseAnalytics
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject

class FirebaseAnalyticsImpl @Inject constructor(val context: Context) : CustomFirebaseAnalytics {
    override suspend fun getAnalytic(): String? =
        suspendCancellableCoroutine { cont ->

            val firebaseAnalytics = FirebaseAnalytics.getInstance(context)

            firebaseAnalytics.appInstanceId
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val id = task.result
                        Log.d("123123", "Firebase ID: $id")
                        cont.resume(id, null)
                    } else {
                        Log.e("123123", "Failed to get ID", task.exception)
                        cont.resume(null, null)
                    }
                }
        }
}
