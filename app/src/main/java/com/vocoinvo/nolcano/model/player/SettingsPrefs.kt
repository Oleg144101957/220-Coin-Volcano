package com.vocoinvo.nolcano.model.player

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsPrefs private constructor(appCtx: Context) {
    private val sp: SharedPreferences =
        appCtx.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    val musicEnabled: StateFlow<Boolean>
        field = MutableStateFlow(sp.getBoolean(KEY_ENABLED, true))
    val musicVolume: StateFlow<Int>
        field = MutableStateFlow(sp.getInt(KEY_VOLUME, 50))

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            KEY_ENABLED -> musicEnabled.value = sp.getBoolean(KEY_ENABLED, true)
            KEY_VOLUME -> musicVolume.value = sp.getInt(KEY_VOLUME, 50)
        }
    }

    init {
        sp.registerOnSharedPreferenceChangeListener(listener)
    }

    fun setMusicEnabled(value: Boolean) =
        sp.edit { putBoolean(KEY_ENABLED, value) }

    fun setMusicVolume(value: Int) =
        sp.edit { putInt(KEY_VOLUME, value.coerceIn(0, 50)) }

    fun currentEnabled(): Boolean = musicEnabled.value
    fun currentVolume(): Int = musicVolume.value

    companion object {
        private const val KEY_ENABLED = "music_enabled"
        private const val KEY_VOLUME = "music_volume"

        @Volatile
        private var instance: SettingsPrefs? = null

        fun getInstance(ctx: Context): SettingsPrefs =
            instance ?: synchronized(this) {
                instance ?: SettingsPrefs(ctx.applicationContext).also { instance = it }
            }
    }
}
