package com.vocoinvo.nolcano.model.repo.impl

import android.content.Context
import com.vocoinvo.nolcano.model.repo.PushServiceInitializer
import com.onesignal.OneSignal
import javax.inject.Inject

class PushServiceInitializerImpl @Inject constructor(val context: Context) :
    PushServiceInitializer {

    override fun initializePushService(advertID: String) {
        OneSignal.initWithContext(context, ONE_SIGNAL_DEV_KEY)
        OneSignal.login(advertID)
        OneSignal.User.pushSubscription.optIn()
    }

    companion object {
        private const val ONE_SIGNAL_DEV_KEY = "d9e3b486-5575-46e5-bc0e-e396a1683fec"
    }
}