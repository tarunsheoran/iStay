package com.tarun.istay

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.tarun.istay.worker.ReminderNotifier
import com.tarun.istay.worker.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Starts Hilt when the app launches. Hilt can then create and share
 * objects like the database across the whole app.
 *
 * Configuration.Provider: tells WorkManager to create workers through Hilt,
 * so ReminderWorker can receive repositories in its constructor.
 * (The matching AndroidManifest change turns off WorkManager's default setup.)
 */
@HiltAndroidApp
class IStayApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var reminderScheduler: ReminderScheduler

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()   // Hilt fills the @Inject fields here
        ReminderNotifier.createChannel(this)
        reminderScheduler.scheduleDaily()
    }
}
