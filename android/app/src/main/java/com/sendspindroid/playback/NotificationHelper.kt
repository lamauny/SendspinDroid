package com.sendspindroid.playback

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationHelper {
    const val CHANNEL_ID = "playback_channel"
    const val NOTIFICATION_ID = 101

    /**
     * Channel for the post-boot "tap to resume" notification. Higher
     * importance than the playback channel so the user actually sees
     * it on their lock screen / notification shade after a reboot.
     */
    const val BOOT_RESUME_CHANNEL_ID = "boot_resume_channel"
    const val BOOT_RESUME_NOTIFICATION_ID = 102

    /** No-op below API 26: channels don't exist there, NotificationCompat ignores the id. */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Music Playback",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Controls for audio playback"
            setShowBadge(false)
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    /** No-op below API 26: channels don't exist there, NotificationCompat ignores the id. */
    fun createBootResumeChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            BOOT_RESUME_CHANNEL_ID,
            "Auto-start reminder",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Tap-to-resume after a reboot when auto-start is enabled"
            setShowBadge(true)
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
