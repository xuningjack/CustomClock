package com.example.android_clock.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import com.example.android_clock.domain.ClockReading
import com.example.android_clock.domain.ClockRepository
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Reads the platform clock and wakes the collector on the next whole second,
 * plus immediately when the system time or zone changes.
 *
 * [ContextCompat.RECEIVER_NOT_EXPORTED] is safe for these system broadcasts
 * and is required once the app targets API 34. core-ktx ignores the flag
 * on Android 8–12, so one registration path covers the whole minSdk range.
 */
class SystemClockRepository(
    private val context: Context,
) : ClockRepository {

    override fun current(): ClockReading = read(ZoneId.systemDefault())

    override fun readings(): Flow<ClockReading> = callbackFlow {
        var zoneId = ZoneId.systemDefault()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
                    zoneId = zoneFrom(intent) ?: ZoneId.systemDefault()
                }
                trySend(read(zoneId))
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        val ticker = launch {
            while (isActive) {
                zoneId = ZoneId.systemDefault()
                trySend(read(zoneId))
                val remainder = System.currentTimeMillis() % 1000L
                delay(1000L - remainder)
            }
        }

        awaitClose {
            ticker.cancel()
            context.unregisterReceiver(receiver)
        }
    }

    private fun read(zoneId: ZoneId): ClockReading {
        return ClockReading(
            time = Instant.now().atZone(zoneId),
            use24Hour = DateFormat.is24HourFormat(context),
        )
    }

    private fun zoneFrom(intent: Intent): ZoneId? {
        val raw = intent.getStringExtra("time-zone") ?: return null
        return runCatching { ZoneId.of(raw) }.getOrNull()
    }
}
