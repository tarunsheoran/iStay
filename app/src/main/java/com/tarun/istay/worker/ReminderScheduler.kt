package com.tarun.istay.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** The one place that talks to WorkManager. */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private companion object {
        const val DAILY_WORK_NAME = "daily_rent_reminders"
        val REMINDER_TIME: LocalTime = LocalTime.of(9, 0)   // 9:00 AM
    }

    /**
     * Schedules the daily check around 9 AM.
     * KEEP = if it's already scheduled, leave it alone. That's why it's safe to
     * call on every app launch without creating duplicates.
     * (Android may shift the exact time a little to save battery.)
     */
    fun scheduleDaily() {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntilNext(REMINDER_TIME).toMillis(), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(DAILY_WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    /** Runs the worker right now and always shows a notification, for testing and demos. */
    fun sendTestReminder() {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInputData(workDataOf(ReminderWorker.KEY_FORCE to true))
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    private fun delayUntilNext(time: LocalTime): Duration {
        val now = LocalDateTime.now()
        var next = now.with(time)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next)
    }
}
