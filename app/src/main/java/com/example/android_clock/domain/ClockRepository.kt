package com.example.android_clock.domain

import kotlinx.coroutines.flow.Flow

/**
 * Source of clock samples. The UI depends on this interface, not on Android.
 */
interface ClockRepository {
    fun current(): ClockReading

    fun readings(): Flow<ClockReading>
}
