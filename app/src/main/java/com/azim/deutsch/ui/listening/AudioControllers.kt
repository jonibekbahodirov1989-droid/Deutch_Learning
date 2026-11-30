package com.azim.deutsch.ui.listening

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.azim.deutsch.data.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class PlayerUi(
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val speed: Float = 1f,
    val ended: Boolean = false,
)

/** Thin wrapper over Media3 ExoPlayer for short local clips in assets/audio. Main thread only. */
class AudioController(context: Context) {
    private val player = ExoPlayer.Builder(context).build()
    private val _state = MutableStateFlow(PlayerUi())
    val state: StateFlow<PlayerUi> = _state.asStateFlow()

    init {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) = tick()
            override fun onPlaybackStateChanged(playbackState: Int) = tick()
        })
    }

    fun load(assetPath: String) {
        player.stop()
        player.clearMediaItems()
        player.setMediaItem(MediaItem.fromUri("asset:///" + ContentRepository.normalizeAssetPath(assetPath)))
        player.setPlaybackParameters(PlaybackParameters(_state.value.speed))
        player.prepare()
        tick()
    }

    fun toggle() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
            player.play()
        }
        tick()
    }

    fun pause() {
        player.pause(); tick()
    }

    fun rewind(ms: Long = 5_000) {
        player.seekTo((player.currentPosition - ms).coerceAtLeast(0)); tick()
    }

    fun seekTo(ms: Long) {
        player.seekTo(ms.coerceAtLeast(0)); tick()
    }

    fun setSpeed(speed: Float) {
        player.setPlaybackParameters(PlaybackParameters(speed))
        _state.value = _state.value.copy(speed = speed)
    }

    fun tick() {
        _state.value = _state.value.copy(
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition.coerceAtLeast(0),
            durationMs = player.duration.takeIf { it > 0 } ?: 0,
            ended = player.playbackState == Player.STATE_ENDED,
        )
    }

    fun release() = player.release()
}

/**
 * Fallback while real recordings are missing: reads the transcript with the tablet's
 * German text-to-speech voice (works offline if a German voice pack is installed).
 */
class TtsController(context: Context) {
    private val _ready = MutableStateFlow<Boolean?>(null)
    val ready: StateFlow<Boolean?> = _ready.asStateFlow()
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            val ok = status == TextToSpeech.SUCCESS &&
                (tts?.setLanguage(Locale.GERMAN) ?: TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
            _ready.value = ok
        }
    }

    fun speak(text: String, speed: Float) {
        tts?.setSpeechRate(speed)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "transcript")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop(); tts?.shutdown(); tts = null
    }
}
