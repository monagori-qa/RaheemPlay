package com.example.toddlerplay.audio

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.sin

class SoundSynthesizer(context: Context) : TextToSpeech.OnInitListener {
  private val sampleRate = 44100
  private val scope = CoroutineScope(Dispatchers.Default)

  private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
  private var ttsReady = false

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      val result = tts?.setLanguage(Locale.US)
      if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
        // Option 1: Find and set a high-fidelity Google offline voice
        try {
          val voices = tts?.voices
          if (!voices.isNullOrEmpty()) {
            // Find a warm Google offline voice (e.g. en-us-x-sfg-local)
            val preferredVoice = voices.firstOrNull { voice ->
              val name = voice.name.lowercase(Locale.US)
              voice.locale.language == "en" &&
              voice.locale.country == "US" &&
              name.contains("en-us-x-") &&
              name.contains("local") &&
              // Prefer typical warm female/gentle sounding local voices
              (name.contains("sfg") || name.contains("iol") || name.contains("tpf") || name.contains("a-local"))
            } ?: voices.firstOrNull { voice ->
              val name = voice.name.lowercase(Locale.US)
              voice.locale.language == "en" &&
              voice.locale.country == "US" &&
              name.contains("en-us-x-") &&
              name.contains("local")
            } ?: voices.firstOrNull { voice ->
              voice.locale.language == "en" && voice.locale.country == "US"
            }

            if (preferredVoice != null) {
              tts?.voice = preferredVoice
            }
          }
        } catch (e: Exception) {
          e.printStackTrace()
        }

        ttsReady = true
        tts?.setPitch(1.35f)   // High-pitched cute child-like voice
        tts?.setSpeechRate(0.85f) // Slightly slower pacing for clarity
      }
    }
  }

  fun speak(text: String) {
    if (ttsReady) {
      // QUEUE_FLUSH stops any currently playing speech to speak the new request instantly
      tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }
  }

  fun shutdown() {
    try {
      tts?.stop()
      tts?.shutdown()
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  private fun playToneSync(frequency: Double, durationMs: Int) {
    try {
      val numSamples = (durationMs * sampleRate) / 1000
      val buffer = ShortArray(numSamples)

      for (i in 0 until numSamples) {
        // Sine wave generation
        val sample = sin(2.0 * Math.PI * i / (sampleRate / frequency))

        // Simple envelope to prevent clicking (fade in/out)
        val envelope = when {
          i < 1000 -> i / 1000.0 // Fade in
          i > numSamples - 3000 -> (numSamples - i) / 3000.0 // Fade out
          else -> 1.0
        }

        buffer[i] = (sample * 32767.0 * envelope).toInt().toShort()
      }

      val audioTrack = AudioTrack(
        AudioManager.STREAM_MUSIC,
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
        buffer.size * 2,
        AudioTrack.MODE_STATIC
      )

      audioTrack.write(buffer, 0, buffer.size)
      audioTrack.play()

      // Keep track active until playback finishes, then release
      Thread.sleep(durationMs.toLong() + 50)
      audioTrack.stop()
      audioTrack.release()
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  fun playTone(frequency: Double, durationMs: Int) {
    scope.launch {
      playToneSync(frequency, durationMs)
    }
  }

  fun playHeroicFanfare() {
    scope.launch {
      playToneSync(261.63, 150) // C4
      playToneSync(329.63, 150) // E4
      playToneSync(392.00, 150) // G4
      playToneSync(523.25, 300) // C5
      playToneSync(392.00, 150) // G4
      playToneSync(523.25, 800) // C5 (held)
    }
  }

  fun playPop() {
    scope.launch {
      try {
        val durationMs = 150
        val numSamples = (durationMs * sampleRate) / 1000
        val buffer = ShortArray(numSamples)
        val durationSec = durationMs / 1000.0

        for (i in 0 until numSamples) {
          val t = i.toDouble() / sampleRate
          // Sweeping frequency from 800Hz down to 200Hz
          val phase = 2.0 * Math.PI * (800.0 * t - 300.0 * t * t / durationSec)
          val sample = sin(phase)

          // Exponential fade out envelope
          val envelope = (numSamples - i).toDouble() / numSamples

          buffer[i] = (sample * 25000.0 * envelope).toInt().toShort()
        }

        val audioTrack = AudioTrack(
          AudioManager.STREAM_MUSIC,
          sampleRate,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
          buffer.size * 2,
          AudioTrack.MODE_STATIC
        )

        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()

        Thread.sleep(durationMs.toLong() + 50)
        audioTrack.stop()
        audioTrack.release()
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }
}
