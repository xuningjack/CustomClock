package com.example.android_clock.ui

import com.example.android_clock.domain.ClockReading
import com.example.android_clock.domain.formatDate
import com.example.android_clock.domain.formatDigitalTime
import com.example.android_clock.domain.handAngles

data class ClockUiState(
    val hourDegrees: Float,
    val minuteDegrees: Float,
    val secondDegrees: Float,
    val digitalTime: String,
    val dateLine: String,
    val contentDescription: String,
)

fun ClockReading.toUiState(): ClockUiState {
    val angles = handAngles()
    val digitalTime = formatDigitalTime()
    val dateLine = formatDate()
    return ClockUiState(
        hourDegrees = angles.hourDegrees,
        minuteDegrees = angles.minuteDegrees,
        secondDegrees = angles.secondDegrees,
        digitalTime = digitalTime,
        dateLine = dateLine,
        contentDescription = "$digitalTime, $dateLine",
    )
}
