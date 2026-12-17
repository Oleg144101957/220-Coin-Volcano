package com.vocoinvo.nolcano.model.player

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.vocoinvo.nolcano.R
import java.lang.ref.WeakReference

object MusicPlayer : DefaultLifecycleObserver {
    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var prefs: SettingsPrefs? = null

    // Retaining applicationContext is safe
    private var appCtxRef: WeakReference<Context>? = null
    private fun appCtx(): Context? = appCtxRef?.get()

    fun init(appContext: Context) {
        if (appCtxRef?.get() != null) return
        val app = appContext.applicationContext
        appCtxRef = WeakReference(app)
        prefs = SettingsPrefs.getInstance(app)
        audioManager = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        // Wait for onStart() before starting playback
    }

    private fun buildPlayer(ctx: Context, volume: Int): MediaPlayer =
        MediaPlayer.create(ctx, R.raw.music).apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            isLooping = true
            setPlayerVolume(volume)
        }

    private fun requestFocus(): Boolean {
        val am = audioManager ?: return true
        val listener = AudioManager.OnAudioFocusChangeListener { change ->
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pause()
                AudioManager.AUDIOFOCUS_LOSS -> {
                    // Permanent focus loss: release resources
                    stop()
                }

                AudioManager.AUDIOFOCUS_GAIN -> {
                    // Focus regained: resume if enabled
                    if (prefs?.currentEnabled() == true) {
                        val ctx = appCtx()
                        if (mediaPlayer == null && ctx != null) start(ctx)
                        else resume()
                    }
                }

                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    val v = (prefs?.currentVolume() ?: 100) / 3
                    mediaPlayer?.setPlayerVolume(v)
                }
            }
        }

        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setOnAudioFocusChangeListener(listener)
            .build()

        focusRequest = req
        val res = try {
            am.requestAudioFocus(req)
        } catch (_: Throwable) {
            // Some devices or versions may throw; treat this as no audio focus
            AudioManager.AUDIOFOCUS_REQUEST_FAILED
        }
        return res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    private fun abandonFocus() {
        try {
            audioManager?.let { am ->
                focusRequest?.let {
                    am.abandonAudioFocusRequest(it)
                }
            }
        } catch (_: Throwable) {
            // ignore
        } finally {
            focusRequest = null
        }
    }

    fun start(ctx: Context, volume: Int? = null) {
        // Request audio focus; do not start if it is denied
        if (!requestFocus()) return

        val vol = volume ?: prefs?.currentVolume() ?: 100

        // Create the player if it does not exist
        if (mediaPlayer == null) {
            mediaPlayer = try {
                buildPlayer(ctx.applicationContext, vol)
            } catch (_: Throwable) {
                // If MediaPlayer.create() failed
                mediaPlayer?.release()
                mediaPlayer = null
                return
            }
        } else {
            // Apply the new volume level if needed
            setVolume(vol)
        }

        try {
            if (prefs?.currentEnabled() == true && mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        } catch (_: IllegalStateException) {
            // Recreate the player and try again defensively
            try {
                mediaPlayer?.release()
            } catch (_: Throwable) {
            }
            mediaPlayer = try {
                buildPlayer(ctx.applicationContext, vol)
            } catch (_: Throwable) {
                mediaPlayer = null
                return
            }
            try {
                if (prefs?.currentEnabled() == true) mediaPlayer?.start()
            } catch (_: Throwable) {
                // Release resources if the retry also fails
                try {
                    mediaPlayer?.release()
                } catch (_: Throwable) {
                }
                mediaPlayer = null
            }
        }
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (_: Throwable) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Throwable) {
        }
        mediaPlayer = null
        abandonFocus()
    }

    fun pause() {
        try {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        } catch (_: Throwable) {
        }
    }

    fun resume() {
        try {
            if (mediaPlayer != null && prefs?.currentEnabled() == true && mediaPlayer?.isPlaying == false) {
                // Restore volume after ducking
                setVolume(prefs?.currentVolume() ?: 100)
                mediaPlayer?.start()
            }
        } catch (_: IllegalStateException) {
            // Recreate the player if playback fails to start
            appCtx()?.let { start(it) }
        }
    }

    fun setVolume(percent: Int) {
        mediaPlayer?.setPlayerVolume(percent)
        prefs?.setMusicVolume(percent)
    }

    fun setEnabled(ctx: Context, enabled: Boolean) {
        prefs?.setMusicEnabled(enabled)
        if (enabled) start(ctx) else stop()
    }

    private fun MediaPlayer.setPlayerVolume(percent: Int) {
        val p = percent.coerceIn(0, 100)
        val v = p / 100f
        try {
            setVolume(v, v)
        } catch (_: Throwable) {
        }
    }

    // Autoplay when the app enters the foreground
    override fun onStart(owner: LifecycleOwner) {
        val ctx = appCtx() ?: return
        if (prefs?.currentEnabled() == true) start(ctx)
    }

    // Pause and release audio focus when entering the background
    override fun onStop(owner: LifecycleOwner) {
        pause()
        // Release audio focus so it can be requested again on return
        abandonFocus()
    }
}
