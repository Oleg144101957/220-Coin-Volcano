package com.vocoinvo.nolcano

import android.app.Application
import com.vocoinvo.nolcano.model.player.MusicPlayer
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        MusicPlayer.init(this)
    }
}
