package com.example.hybridtracker

import com.example.hybridtracker.service.RunTrackingState
import org.junit.Assert.assertEquals
import org.junit.Test

class RunTrackingStateTest {

    @Test
    fun distanceKm_convertsMetersAccurately() {
        val state = RunTrackingState(distanceMeters = 5_250.0)
        assertEquals(5.25, state.distanceKm, 0.001)
    }

    @Test
    fun avgPacePerKm_returnsPlaceholderWhenDistanceTooLow() {
        val state = RunTrackingState(distanceMeters = 20.0, elapsedSeconds = 30)
        assertEquals("--:--", state.avgPacePerKm)
    }

    @Test
    fun avgPacePerKm_returnsPlaceholderWhenElapsedIsZero() {
        val state = RunTrackingState(distanceMeters = 5_000.0, elapsedSeconds = 0)
        assertEquals("--:--", state.avgPacePerKm)
    }

    @Test
    fun avgPacePerKm_formatsValidPaceCorrectly() {
        // 5 km in 1500 seconds = 300 sec/km = 05:00 /km
        val state = RunTrackingState(distanceMeters = 5_000.0, elapsedSeconds = 1_500)
        assertEquals("05:00", state.avgPacePerKm)
    }
}