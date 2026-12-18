
package com.prince.jarvis

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class NotificationListenerService : NotificationListenerService() {

    companion object {
        private const val TAG = "JarvisNotifications"

        @Volatile
        var latestNotification: String? = null
            private set
    }

    override fun onNotificationPosted(
        sbn: StatusBarNotification
    ) {
        val packageName = sbn.packageName

        val supportedApps = setOf(
            "com.facebook.orca",
            "com.facebook.katana",
            "com.google.android.apps.messaging",
            "com.whatsapp",
            "com.zhiliaoapp.musically"
        )

        if (packageName !in supportedApps) return

        val extras = sbn.notification.extras

        val title = extras.getCharSequence(
            Notification.EXTRA_TITLE
        )?.toString() ?: return

        val message = extras.getCharSequence(
            Notification.EXTRA_TEXT
        )?.toString() ?: return

        if (message.isBlank()) return

        latestNotification = "$title: $message"

        Log.d(
            TAG,
            "Supported app notification received: $packageName"
        )
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification
    ) {
        Log.d(TAG, "Notification removed")
    }
}
