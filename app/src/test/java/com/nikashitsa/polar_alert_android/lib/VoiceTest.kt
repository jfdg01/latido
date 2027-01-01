package com.nikashitsa.polar_alert_android.lib

import com.nikashitsa.polar_alert_android.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceTest {
    @Test
    fun theZoneAlertsHaveAVoiceLine() {
        assertEquals(R.string.voice_too_high, voiceLine(SoundType.TOO_HIGH))
        assertEquals(R.string.voice_too_low, voiceLine(SoundType.TOO_LOW))
        assertEquals(R.string.voice_good, voiceLine(SoundType.GOOD))
    }

    @Test
    fun theBeepsAndTheConnectionAlertsKeepTheirWav() {
        assertNull(voiceLine(SoundType.HIGH_BEEP))
        assertNull(voiceLine(SoundType.LOW_BEEP))
        assertNull(voiceLine(SoundType.CONNECTED))
        assertNull(voiceLine(SoundType.DISCONNECTED))
        assertNull(voiceLine(SoundType.RECONNECTING))
    }
}
