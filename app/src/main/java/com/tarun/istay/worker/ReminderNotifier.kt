package com.tarun.istay.worker

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tarun.istay.MainActivity
import com.tarun.istay.R
import com.tarun.istay.domain.Reminder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Shows reminders as Android notifications. */
@Singleton
class ReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_ID = "rent_reminders"

        /**
         * Since Android 8, every notification belongs to a "channel" that users can
         * turn on or off in Settings. Creating it again is harmless, so we do it on every launch.
         */
        fun createChannel(context: Context) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Rent reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Rent due dates, overdue rent, bills and agreement expiry"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    // We check areNotificationsEnabled() first, and catch the rare SecurityException,
    // so the lint warning about the permission check is safe to suppress here.
    @SuppressLint("MissingPermission")
    fun show(reminder: Reminder) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return   // user said no; respect it

        // Tapping the notification opens the app.
        val openApp = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            reminder.id,
            openApp,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(reminder.title)
            .setContentText(reminder.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(reminder.message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            manager.notify(reminder.id, notification)
        } catch (e: SecurityException) {
            // Permission was revoked between the check and now; nothing to do.
        }
    }
}
