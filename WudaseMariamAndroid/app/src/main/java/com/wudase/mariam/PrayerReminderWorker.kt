package com.wudase.mariam

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.wudase.mariam.data.ReminderPrefs
import kotlinx.coroutines.runBlocking
import java.util.Calendar

class PrayerReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val c = applicationContext
        val cfg = ReminderPrefs.load(c)
        if (!cfg.enabled) return Result.success()

        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1 // 0=Sunday
        if (today !in cfg.days) return Result.success()

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        val content = runBlocking { com.wudase.mariam.data.ContentRepository.load(c) }
        val lang = cfg.lang.ifBlank { content.defaultLanguage }
        val part = if (cfg.partMode == "daily") {
            content.parts.first { it.id == "zeweter" }
        } else {
            content.parts.firstOrNull { it.dayOfWeek == today } ?: content.parts.first { it.id == "zeweter" }
        }

        ensureChannel(c)

        val intent = Intent(c, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_PART_ID, part.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            c, 1001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = if (lang == "en") content.appName else content.appNameAm
        val notif = NotificationCompat.Builder(c, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(part.titleIn(lang))
            .setContentText(title)
            .setStyle(NotificationCompat.BigTextStyle().bigText(part.headerIn(lang).ifBlank { title }))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(c).notify(NOTIF_ID, notif)
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "prayer_reminders"
        const val NOTIF_ID = 1001

        fun ensureChannel(c: Context) {
            if (Build.VERSION.SDK_INT >= 26) {
                val nm = c.getSystemService(NotificationManager::class.java)
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    nm.createNotificationChannel(
                        NotificationChannel(CHANNEL_ID, "Prayer reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                            description = "Daily Wudase Mariam prayer reminders"
                        }
                    )
                }
            }
        }
    }
}
