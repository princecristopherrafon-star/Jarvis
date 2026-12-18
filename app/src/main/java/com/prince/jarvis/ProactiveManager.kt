
package com.prince.jarvis

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

class ProactiveManager(private val context: Context) {

    companion object {
        private const val PREFS = "jarvis_schedules"
        const val EXTRA_REMINDER = "reminder_message"

        private val reminders = listOf(
            Triple(7, 0, "Good morning, Boss. Have a productive day."),
            Triple(8, 0, "Boss, your daily summary is ready to review."),
            Triple(21, 0, "Good evening, Boss. Time to review your day."),
            Triple(23, 0, "Boss, it is time to prepare for sleep.")
        )
    }

    fun scheduleDailyReminders() {
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        reminders.forEachIndexed { index, reminder ->
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, reminder.first)
                set(Calendar.MINUTE, reminder.second)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)

                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val intent = Intent(
                context,
                JarvisReminderReceiver::class.java
            ).apply {
                putExtra(EXTRA_REMINDER, reminder.third)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                2000 + index,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        }

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("reminders_scheduled", true)
            .apply()
    }
}

class JarvisReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val message = intent.getStringExtra(
            ProactiveManager.EXTRA_REMINDER
        ) ?: return

        val serviceIntent = Intent(
            context,
            JarvisService::class.java
        ).apply {
            action = JarvisService.ACTION_SPEAK
            putExtra(JarvisService.EXTRA_TEXT, message)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}
