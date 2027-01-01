package com.nikashitsa.polar_alert_android.lib

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.annotation.StringRes
import com.nikashitsa.polar_alert_android.R
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/** Spoken sounds have per-language versions in `res/raw-<tag>/`; the beeps are shared. */
enum class SoundType(val resId: Int) {
    HIGH_BEEP(R.raw.high_beep),
    LOW_BEEP(R.raw.low_beep),
    CONNECTED(R.raw.connected),
    DISCONNECTED(R.raw.disconnected),
    RECONNECTING(R.raw.reconnecting),
    GOOD(R.raw.good),
    TOO_HIGH(R.raw.too_high),
    TOO_LOW(R.raw.too_low),
}

@StringRes
fun voiceLine(type: SoundType): Int? = when (type) {
    SoundType.TOO_HIGH -> R.string.voice_too_high
    SoundType.TOO_LOW -> R.string.voice_too_low
    SoundType.GOOD -> R.string.voice_good
    else -> null
}

@Singleton
class SoundManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    settings: SettingsRepository,
    @ApplicationScope scope: CoroutineScope,
) {
    private val soundPool: SoundPool
    private val voice: TextToSpeech

    // Swapped whole rather than mutated, since it is loaded off the main thread.
    @Volatile
    private var soundMap: Map<SoundType, Int> = emptyMap()
    @Volatile
    private var localizedContext: Context = context
    @Volatile
    private var language: AppLanguage = AppLanguage.resolve(null)
    @Volatile
    private var name = ""
    @Volatile
    var roomLetter: String? = null
    @Volatile
    private var voiceReady = false
    private var voiceLocale: Locale? = null

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        // The engine starts in the background. Until it is ready, the zone alerts play the .wav.
        voice = TextToSpeech(context) { status ->
            voiceReady = status == TextToSpeech.SUCCESS
            if (!voiceReady) Log.w(TAG, "voice: the TextToSpeech engine did not start ($status)")
        }
        // The same attributes as the beeps, so the voice and the beep sound at the same level.
        voice.setAudioAttributes(audioAttributes)

        // The application context ignores the in-app language, so load through a context
        // localized to it, and reload whenever the user picks another language.
        scope.launch {
            settings.languageFlow.distinctUntilChanged().collect { tag ->
                language = AppLanguage.resolve(tag)
                localizedContext = context.withLanguage(tag)
                load(localizedContext)
            }
        }
        scope.launch {
            settings.nameFlow.collect { name = it }
        }
    }

    private fun load(localizedContext: Context) {
        val old = soundMap
        soundMap = SoundType.entries.associateWith { soundPool.load(localizedContext, it.resId, 1) }
        old.values.forEach(soundPool::unload)
    }

    fun play(type: SoundType, volume: Int) {
        if (speak(type, volume)) return
        soundMap[type]?.let { soundId ->
            val volumeFloat = volume / 100f
            soundPool.play(soundId, volumeFloat, volumeFloat, 1, 0, 1f)
        }
    }

    /**
     * Says the line of [type] with the runner's name, and returns false when the .wav must play
     * instead. An alert without the name is better than an alert that does not sound.
     */
    private fun speak(type: SoundType, volume: Int): Boolean {
        val line = voiceLine(type) ?: return false
        val runner = name.ifEmpty { roomLetter ?: localizedContext.getString(R.string.default_name) }
        return say(localizedContext.getString(line, runner), volume)
    }

    /**
     * Says a line about the partner. A line without the voice says nothing: a .wav without the name sounds like an alert of my own runner.
     */
    fun sayPartner(@StringRes line: Int, partner: String, volume: Int) {
        say(localizedContext.getString(line, partner), volume)
    }

    /** A line that comes while another sounds waits for its turn, so the runner loses no alert. */
    private fun say(text: String, volume: Int): Boolean {
        if (!voiceReady) {
            Log.w(TAG, "voice: the engine is not ready for \"$text\"")
            return false
        }
        // setLanguage takes about 200 ms on the main thread, so it runs only for a new language.
        val locale = Locale.forLanguageTag(language.tag)
        if (locale != voiceLocale) {
            val available = voice.setLanguage(locale)
            if (available < TextToSpeech.LANG_AVAILABLE) {
                Log.w(TAG, "voice: no voice for ${language.tag} ($available) for \"$text\"")
                return false
            }
            voiceLocale = locale
        }
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume / 100f) }
        if (voice.speak(text, TextToSpeech.QUEUE_ADD, params, text) != TextToSpeech.SUCCESS) {
            Log.w(TAG, "voice: speak failed for \"$text\"")
            return false
        }
        Log.d(TAG, "voice \"$text\"")
        return true
    }

    fun release() {
        soundPool.release()
        voice.shutdown()
    }

    private companion object {
        // The tag of the alert lines, so `logcat -s Alerts:D` shows the voice too.
        const val TAG = "Alerts"
    }
}
