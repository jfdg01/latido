package com.nikashitsa.polar_alert_android.lib

import androidx.datastore.preferences.core.mutablePreferencesOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HealthRestingTest {
    private fun after(source: RestingSource, read: Int?) = mutablePreferencesOf(
        SettingsKeys.restingSource to source.name,
        SettingsKeys.restingHr to 66,
        SettingsKeys.healthRestingHr to 50,
    ).apply { putHealthResting(read) }

    @Test
    fun aReadingAlsoFillsTheTypedValue() {
        val prefs = after(RestingSource.HEALTH, 55)
        assertEquals(55, prefs[SettingsKeys.healthRestingHr])
        assertEquals(55, prefs[SettingsKeys.restingHr])
    }

    @Test
    fun noReadingKeepsTheTypedValue() {
        val prefs = after(RestingSource.HEALTH, null)
        assertNull(prefs[SettingsKeys.healthRestingHr])
        assertEquals(66, prefs[SettingsKeys.restingHr])
    }

    @Test
    fun aLateReadingKeepsWhatTheUserTypes() {
        assertEquals(66, after(RestingSource.MANUAL, 55)[SettingsKeys.restingHr])
    }
}
