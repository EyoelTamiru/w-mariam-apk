package com.wudase.mariam

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.wudase.mariam.data.ReminderPrefs
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val WORK_NAME = "prayer-reminder"

    /** Enqueue (or replace) the daily reminder work, first firing at the next configured time. */
    fun enqueue(context: Context) {
        val cfg = ReminderPrefs.load(context)
        if (!cfg.enabled) { cancel(context); return }

        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, cfg.hour)
            set(Calendar.MINUTE, cfg.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val delayMs = next.timeInMillis - now.timeInMillis

        val req = PeriodicWorkRequestBuilder<PrayerReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME, ExistingPeriodicWorkPolicy.REPLACE, req,
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
