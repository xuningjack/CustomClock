package com.example.android_clock.domain

import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class ClockReadingTest {

    @Test
    fun noon_pointsEveryHandAtTwelve() {
        val angles = reading(hour = 12, minute = 0, second = 0).handAngles()
        assertEquals(0f, angles.hourDegrees, 0.001f)
        assertEquals(0f, angles.minuteDegrees, 0.001f)
        assertEquals(0f, angles.secondDegrees, 0.001f)
    }

    @Test
    fun midnight_matchesNoon() {
        val noon = reading(hour = 12, minute = 0, second = 0).handAngles()
        val midnight = reading(hour = 0, minute = 0, second = 0).handAngles()
        assertEquals(noon, midnight)
    }

    @Test
    fun threeOClock_isAQuarterTurn() {
        val angles = reading(hour = 15, minute = 0, second = 0).handAngles()
        assertEquals(90f, angles.hourDegrees, 0.001f)
        assertEquals(0f, angles.minuteDegrees, 0.001f)
    }

    @Test
    fun halfPastSix_movesTheHourHandHalfwayTowardSeven() {
        val angles = reading(hour = 6, minute = 30, second = 0).handAngles()
        assertEquals(195f, angles.hourDegrees, 0.001f)
        assertEquals(180f, angles.minuteDegrees, 0.001f)
        assertEquals(0f, angles.secondDegrees, 0.001f)
    }

    @Test
    fun thirtySeconds_advancesMinuteAndSecondHands() {
        val angles = reading(hour = 10, minute = 0, second = 30).handAngles()
        assertEquals(180f, angles.secondDegrees, 0.001f)
        assertEquals(3f, angles.minuteDegrees, 0.001f)
        assertEquals(300.25f, angles.hourDegrees, 0.001f)
    }

    @Test
    fun digitalTime_followsTwelveAndTwentyFourHourPattern() {
        val sample = reading(hour = 15, minute = 30, second = 45)
        assertEquals("15:30:45", sample.copy(use24Hour = true).formatDigitalTime(Locale.US))
        val twelveHour = sample.copy(use24Hour = false)
            .formatDigitalTime(Locale.US)
            .replace('\u202F', ' ')
            .replace('\u00A0', ' ')
        assertEquals("3:30:45 PM", twelveHour)
    }

    private fun reading(hour: Int, minute: Int, second: Int): ClockReading {
        val time = LocalDateTime.of(2026, 12, 12, hour, minute, second)
            .atZone(ZoneOffset.UTC)
        return ClockReading(time = time, use24Hour = true)
    }
}
