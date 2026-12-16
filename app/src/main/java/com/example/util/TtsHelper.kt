package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TtsSegment(
  val tag: String,
  val text: String,
  val pitch: Float = 1.0f,
  val pauseAfterMs: Long = 350L,
)

class TtsHelper(context: Context) {
  private var tts: TextToSpeech? = null
  private var isReady: Boolean = false
  private var isJapaneseSupported: Boolean = false

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var sequenceJob: Job? = null
  @Volatile private var activeDeferred: CompletableDeferred<Unit>? = null
  @Volatile private var activeUtteranceId: String? = null

  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  private val _activeSegmentTag = MutableStateFlow<String?>(null)
  val activeSegmentTag: StateFlow<String?> = _activeSegmentTag.asStateFlow()

  private val _speechRate = MutableStateFlow(0.90f)
  val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

  init {
    tts =
      TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val result = tts?.setLanguage(Locale.JAPANESE)
          isReady = true
          isJapaneseSupported =
            result != TextToSpeech.LANG_MISSING_DATA &&
              result != TextToSpeech.LANG_NOT_SUPPORTED
          tts?.setSpeechRate(_speechRate.value)
          tts?.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
              override fun onStart(utteranceId: String?) = Unit

              override fun onDone(utteranceId: String?) {
                if (utteranceId == activeUtteranceId) {
                  activeDeferred?.complete(Unit)
                }
              }

              @Deprecated("Deprecated in Java")
              override fun onError(utteranceId: String?) {
                if (utteranceId == activeUtteranceId) {
                  activeDeferred?.complete(Unit)
                }
              }

              override fun onError(utteranceId: String?, errorCode: Int) {
                if (utteranceId == activeUtteranceId) {
                  activeDeferred?.complete(Unit)
                }
              }

              override fun onStop(utteranceId: String?, interrupted: Boolean) {
                if (utteranceId == activeUtteranceId) {
                  activeDeferred?.complete(Unit)
                }
              }
            }
          )
        }
      }
  }

  fun setSpeechRate(rate: Float) {
    val clamped = rate.coerceIn(0.65f, 1.35f)
    _speechRate.value = clamped
    tts?.setSpeechRate(clamped)
  }

  /**
   * Speaks a single Japanese text immediately. Returns false if Japanese TTS is unavailable.
   */
  fun speak(text: String, pitch: Float = 1.0f): Boolean {
    if (!isReady || !isJapaneseSupported) return false
    stopSequenceOnly()
    tts?.setPitch(pitch)
    tts?.setSpeechRate(_speechRate.value)
    val id = "single_${System.nanoTime()}"
    activeUtteranceId = id
    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    return true
  }

  /**
   * Plays an ordered list of segments sequentially with per-segment pitch and silent pauses.
   */
  fun playSequence(segments: List<TtsSegment>): Boolean {
    if (!isReady || !isJapaneseSupported || segments.isEmpty()) return false
    stop()
    sequenceJob =
      scope.launch {
        _isPlaying.value = true
        try {
          for (segment in segments) {
            _activeSegmentTag.value = segment.tag
            val done = CompletableDeferred<Unit>()
            val uttId = "seq_${segment.tag}_${System.nanoTime()}"
            activeUtteranceId = uttId
            activeDeferred = done
            tts?.setPitch(segment.pitch)
            tts?.setSpeechRate(_speechRate.value)
            val status = tts?.speak(segment.text, TextToSpeech.QUEUE_FLUSH, null, uttId)
            if (status != TextToSpeech.SUCCESS) {
              done.complete(Unit)
            }
            done.await()
            if (segment.pauseAfterMs > 0L) {
              delay(segment.pauseAfterMs)
            }
          }
        } finally {
          _isPlaying.value = false
          _activeSegmentTag.value = null
          activeDeferred = null
          activeUtteranceId = null
        }
      }
    return true
  }

  fun stop() {
    stopSequenceOnly()
    tts?.stop()
    _isPlaying.value = false
    _activeSegmentTag.value = null
  }

  private fun stopSequenceOnly() {
    sequenceJob?.cancel()
    sequenceJob = null
    activeDeferred?.complete(Unit)
    activeDeferred = null
    activeUtteranceId = null
  }

  fun shutdown() {
    stop()
    tts?.shutdown()
    tts = null
    isReady = false
  }
}
