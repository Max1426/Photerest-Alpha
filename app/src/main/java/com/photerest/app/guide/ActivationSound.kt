package com.photerest.app.guide
import com.photerest.app.R

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Preloaded local cue. Never queues a play after loading or changes device volume. */
internal class ActivationSound(context: Context) {
    var ready by mutableStateOf(false); private set
    private var released = false
    private var stream = 0
    private val pool = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    init {
        pool.setOnLoadCompleteListener { _, _, status -> if (!released) ready = status == 0 }
    }
    private val sample = pool.load(context, R.raw.guide_activation_ding, 1)
    fun play() {
        if (!ready || released) return
        stop()
        stream = pool.play(sample, 1f, 1f, 1, 0, 1f)
    }
    fun stop() { if (!released && stream != 0) pool.stop(stream); stream = 0 }
    fun release() { stop(); released = true; ready = false; pool.release() }
}
