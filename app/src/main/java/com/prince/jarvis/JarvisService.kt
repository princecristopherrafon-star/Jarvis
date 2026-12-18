
package com.prince.jarvis

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import java.util.Locale

class JarvisService : Service(), TextToSpeech.OnInitListener {

    companion object {
        const val ACTION_SPEAK = "com.prince.jarvis.ACTION_SPEAK"
        const val EXTRA_TEXT = "speech_text"

        private const val CHANNEL_ID = "jarvis_assistant"
        private const val NOTIFICATION_ID = 1001
        private const val UTTERANCE_ID = "JARVIS_RESPONSE"
    }

    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: String? = null

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()

        textToSpeech = TextToSpeech(this, this)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        startAssistantForeground()

        if (intent?.action == ACTION_SPEAK) {
            val message = intent.getStringExtra(EXTRA_TEXT)

            if (!message.isNullOrBlank()) {
                pendingSpeech = message.trim()

                if (ttsReady) {
                    speakPendingMessage()
                }
            } else {
                stopAssistant()
            }
        } else {
            stopAssistant()
        }

        return START_NOT_STICKY
    }

    private fun startAssistantForeground() {
        val notification = createNotification()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(
                NOTIFICATION_ID,
                notification
            )
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            ttsReady = false
            stopAssistant()
            return
        }

        val result = textToSpeech?.setLanguage(Locale.US)

        ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED

        if (!ttsReady) {
            stopAssistant()
            return
        }

        textToSpeech?.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {

                override fun onStart(utteranceId: String?) {
                }

                override fun onDone(utteranceId: String?) {
                    stopAssistant()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    stopAssistant()
                }

                override fun onError(
                    utteranceId: String?,
                    errorCode: Int
                ) {
                    stopAssistant()
                }
            }
        )

        speakPendingMessage()
    }

    private fun speakPendingMessage() {
        val message = pendingSpeech ?: return

        pendingSpeech = null

        val result = textToSpeech?.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            UTTERANCE_ID
        )

        if (result != TextToSpeech.SUCCESS) {
            stopAssistant()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "JARVIS Assistant",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "JARVIS voice assistant status"
            }

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("JARVIS")
            .setContentText("Speaking to Boss...")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun stopAssistant() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }

        stopSelf()
    }

    override fun onDestroy() {
        ttsReady = false
        pendingSpeech = null

        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
