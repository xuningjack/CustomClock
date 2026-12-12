package com.example.android_clock.domain

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * One sample of the system clock.
 *
 * [time] is the zoned civil time. Hand angles treat 0° as 12 o'clock and
 * increase clockwise, matching the original `AnalogClock` rotation.
 */
data class ClockReading(
    val time: ZonedDateTime,
    val use24Hour: Boolean,
)

data class HandAngles(
    val hourDegrees: Float,
    val minuteDegrees: Float,
    val secondDegrees: Float,
)

fun ClockReading.handAngles(): HandAngles {
    val local = time.toLocalTime()
    val seconds = local.second.toFloat()
    val minutes = local.minute + seconds / 60f
    val hours = (local.hour % 12) + minutes / 60f
    return HandAngles(
        hourDegrees = hours / 12f * 360f,
        minuteDegrees = minutes / 60f * 360f,
        secondDegrees = seconds / 60f * 360f,
    )
}

fun ClockReading.formatDigitalTime(locale: Locale = Locale.getDefault()): String {
    val pattern = if (use24Hour) "HH:mm:ss" else "h:mm:ss a"
    return DateTimeFormatter.ofPattern(pattern)
        .withLocale(locale)
        .format(time.toLocalTime())
}

fun ClockReading.formatDate(locale: Locale = Locale.getDefault()): String {
    return DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
        .withLocale(locale)
        .format(time)
}
