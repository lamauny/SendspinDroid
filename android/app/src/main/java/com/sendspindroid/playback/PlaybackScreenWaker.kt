package com.sendspindroid.playback

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.util.Log
import com.sendspindroid.MainActivity

/**
 * Turns the screen on and brings SendSpinDroid to the front when the server
 * starts playback (setting "Wake screen on playback").
 *
 * Two parts, as either may be refused: a short wake lock that switches the
 * screen on by itself, and the start of [MainActivity], which shows over the
 * lock screen (see MainActivity.EXTRA_WAKE_FOR_PLAYBACK). Up to Android 9 a
 * service may start an activity; from Android 10 the system only lets it if
 * the app may draw over other apps, otherwise the screen still turns on, on
 * the lock screen.
 */
internal object PlaybackScreenWaker {
    private const val TAG = "PlaybackScreenWaker"
    private const val WAKE_TIMEOUT_MS = 10_000L

    fun wake(context: Context) {
        Log.i(TAG, "Playback started: turning the screen on")
        try {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            // Deprecated, but the only way for a service to switch the screen
            // on; ON_AFTER_RELEASE keeps it on for the normal timeout after.
            @Suppress("DEPRECATION")
            powerManager.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
                "SendSpinDroid:WakeForPlayback"
            ).acquire(WAKE_TIMEOUT_MS)
        } catch (e: RuntimeException) {
            Log.w(TAG, "Could not turn the screen on", e)
        }

        try {
            context.startActivity(
                Intent(context, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_WAKE_FOR_PLAYBACK, true)
                    .addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    )
            )
        } catch (e: RuntimeException) {
            // Background activity start refused (Android 10+ without overlay permission)
            Log.w(TAG, "Could not bring the app to the front (API ${Build.VERSION.SDK_INT})", e)
        }
    }
}
