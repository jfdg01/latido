package com.nikashitsa.polar_alert_android.lib

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RestingSourceMigrationTest {
    private fun migrated(prefs: Preferences) = runBlocking { RestingSourceMigration.migrate(prefs) }

    @Test
    fun theSourceIsTheValueInUse() {
        val typed = preferencesOf(SettingsKeys.restingHr to 60, SettingsKeys.healthRestingHr to 55)
        assertEquals("MANUAL", migrated(typed)[SettingsKeys.restingSource])
        assertEquals(60, migrated(typed)[SettingsKeys.restingHr])
        val health = preferencesOf(SettingsKeys.healthRestingHr to 55)
        assertEquals("HEALTH", migrated(health)[SettingsKeys.restingSource])
    }

    @Test
    fun aNewUserAndAChosenSourceStayAsTheyAre() = runBlocking {
        assertFalse(RestingSourceMigration.shouldMigrate(preferencesOf()))
        val chosen = preferencesOf(SettingsKeys.restingSource to "HEALTH", SettingsKeys.restingHr to 60)
        assertFalse(RestingSourceMigration.shouldMigrate(chosen))
    }
}
