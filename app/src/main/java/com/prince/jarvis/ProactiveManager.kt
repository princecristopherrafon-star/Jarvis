
package com.prince.jarvis

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.Calendar

class ProactiveManager(private val context: Context) {

    companion object {
        const val EXTRA_REMINDER = "reminder_message"
        const val EXTRA_REMINDER_ID = "reminder_id"

        private const val CHANNEL_ID = "jarvis_daily_reminders"

        private data class Reminder(
            val id: Int,
            val hour: Int,
            val minute: Int,
            val message: String
        )

        private val reminders = listOf(
            Reminder(
                2000,
                7,
                0,
                "Good morning, Boss. Have a productive day."
            ),
            Reminder(
                2001,
                8,
                0,
                "Boss, your daily summary is ready to review."
            ),
            Reminder(
                2002,
                21,
                0,
                "Good evening, Boss. Time to review your day."
            ),
            Reminder(
                2003,
                23,
                0,
                "Boss, it is time to prepare for sleep."
            )
        )

        fun scheduleNextReminder(
            context: Context,
            reminderId: Int
        ) {
            val reminder = reminders.find {
                it.id == reminderId
            } ?: return

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, reminder.hour)
                set(Calendar.MINUTE, reminder.minute)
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
                putExtra(EXTRA_REMINDER_ID, reminder.id)
                putExtra(EXTRA_REMINDER, reminder.message)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reminder.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager = context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

            val triggerTime = calendar.timeInMillis

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }

            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )

            } else {

                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        }
    }

    fun scheduleDailyReminders() {
        reminders.forEach { reminder ->
            scheduleNextReminder(context, reminder.id)
        }
    }
}

class JarvisReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val message = intent.getStringExtra(
            ProactiveManager.EXTRA_REMINDER
        ) ?: return

        val reminderId = intent.getIntExtra(
            ProactiveManager.EXTRA_REMINDER_ID,
            -1
        )

        if (reminderId == -1) return

        showReminderNotification(
            context,
            reminderId,
            message
        )

        ProactiveManager.scheduleNextReminder(
            context,
            reminderId
        )
    }

    private fun showReminderNotification(
        context: Context,
        reminderId: Int,
        message: String
    ) {
        val notificationManager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "jarvis_daily_reminders",
                "JARVIS Daily Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily reminders from JARVIS"
            }

            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(
            context,
            MainActivity::class.java
        )

        val contentIntent = PendingIntent.getActivity(
            context,
            reminderId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            "jarvis_daily_reminders"
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("JARVIS")
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                reminderId,
                notification
            )
        } catch (_: SecurityException) {
            // Notifications are unavailable without permission.
        }
    }
}
