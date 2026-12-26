package com.nikashitsa.polar_alert_android.lib

import org.junit.Assert.assertEquals
import org.junit.Test

class HeartZonesTest {
    @Test
    fun zonesFollowKarvonenWithoutGaps() {
        // Reserve of 120 BPM: 60% is 72 and 70% is 84.
        assertEquals(132..143, HeartZones.range(2, 60, 180))
        assertEquals(144..155, HeartZones.range(3, 60, 180))
        assertEquals(168..180, HeartZones.range(5, 60, 180))
    }

    @Test
    fun peakComesFromAge() {
        assertEquals(180, HeartZones.peakFromAge(40))
        assertEquals(152, HeartZones.peakFromAge(80))
    }

    @Test
    fun aPulseHasTheZoneThatHoldsIt() {
        assertEquals(0, HeartZones.of(119, 60, 180))
        assertEquals(1, HeartZones.of(120, 60, 180))
        assertEquals(2, HeartZones.of(143, 60, 180))
        assertEquals(3, HeartZones.of(144, 60, 180))
        assertEquals(5, HeartZones.of(195, 60, 180))
    }
}
