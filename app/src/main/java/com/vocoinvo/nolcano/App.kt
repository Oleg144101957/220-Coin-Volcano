package com.vocoinvo.nolcano

import android.app.Application
import com.google.firebase.FirebaseApp
import com.vocoinvo.nolcano.model.player.MusicPlayer
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(applicationContext)
        MusicPlayer.init(this)
    }
}
