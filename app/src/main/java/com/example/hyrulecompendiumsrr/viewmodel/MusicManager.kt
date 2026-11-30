package com.example.hyrulecompendiumsrr.viewmodel

import android.content.Context
import android.media.MediaPlayer
import com.example.hyrulecompendiumsrr.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object MusicManager {
    private var mediaPlayer: MediaPlayer? = null

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    fun init(context: Context) {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(context.applicationContext, R.raw.zelda_bgm)?.apply {
                isLooping = true
                setVolume(0.5f, 0.5f)
            }
        }
    }

    fun startIfNotMuted() {
        if (!_isMuted.value && mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
        }
    }

    fun pause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    fun toggleMute() {
        val newMutedState = !_isMuted.value
        _isMuted.value = newMutedState
        if (newMutedState) {
            pause()
        } else {
            startIfNotMuted()
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}