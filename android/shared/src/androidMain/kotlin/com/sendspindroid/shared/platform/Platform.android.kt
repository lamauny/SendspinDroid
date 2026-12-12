package com.sendspindroid.shared.platform

import android.os.Build
import android.os.SystemClock

actual object Platform {
    actual fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()
    actual fun currentTimeMillis(): Long = System.currentTimeMillis()

    // CLOCK_BOOTTIME goes on through deep sleep and CLOCK_MONOTONIC stops.
    // The monotonic read is bracketed so that a preemption between the reads
    // cannot pass for sleep: the tightest bracket of three is used.
    actual fun suspendedTimeMicros(): Long {
        var best = Long.MAX_VALUE
        var value = 0L
        repeat(3) {
            val before = SystemClock.elapsedRealtimeNanos()
            val monotonic = System.nanoTime()
            val after = SystemClock.elapsedRealtimeNanos()
            if (after - before < best) {
                best = after - before
                value = (before + (after - before) / 2 - monotonic) / 1000
            }
            if (best < 100_000L) return value
        }
        return value
    }
    // java.util.Base64 is API 26+; Kotlin's decoder with optional padding
    // accepts what java.util.Base64.getDecoder() accepts.
    actual fun base64Decode(input: String): ByteArray =
        base64Decoder.decode(input)

    @OptIn(kotlin.io.encoding.ExperimentalEncodingApi::class)
    private val base64Decoder =
        kotlin.io.encoding.Base64.withPadding(kotlin.io.encoding.Base64.PaddingOption.PRESENT_OPTIONAL)
    actual fun manufacturer(): String = Build.MANUFACTURER
}
