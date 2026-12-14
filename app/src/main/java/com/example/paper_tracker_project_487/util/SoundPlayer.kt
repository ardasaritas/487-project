package com.example.paper_tracker_project_487.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.paper_tracker_project_487.R

// Plays the short bookmark sounds. SoundPool keeps the clips in memory, so they start at once.
class SoundPlayer(context: Context) {

    // maxStreams = 1: a new sound stops the previous one, so quick swipes do not pile up
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(1)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    // Loading starts here and finishes in the background
    private val addSound = soundPool.load(context, R.raw.bookmark_add, 1)
    private val removeSound = soundPool.load(context, R.raw.bookmark_remove, 1)

    fun playBookmarkAdded() = play(addSound)

    fun playBookmarkRemoved() = play(removeSound)

    // Frees the memory. The object cannot be used after this.
    fun release() = soundPool.release()

    private fun play(soundId: Int) {
        // left volume, right volume, priority, loop (0 = once), speed
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }
}
