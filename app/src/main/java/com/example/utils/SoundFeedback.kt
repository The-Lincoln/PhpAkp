package com.example.utils

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

enum class SoundType {
    BEEP,
    SCAN,
    CLEAN,
    SUCCESS,
    ALERT,
    POP
}

class SoundFeedback {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isMuted: Boolean = false

    fun play(type: SoundType) {
        if (isMuted) return
        scope.launch {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 28)
                when (type) {
                    SoundType.BEEP -> tone.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
                    SoundType.POP -> tone.startTone(ToneGenerator.TONE_PROP_ACK, 55)
                    SoundType.SCAN -> tone.startTone(ToneGenerator.TONE_SUP_PIP, 100)
                    SoundType.CLEAN -> tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                    SoundType.SUCCESS -> tone.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                    SoundType.ALERT -> tone.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 240)
                }
                Thread.sleep(280)
                tone.release()
            }
        }
    }
}
