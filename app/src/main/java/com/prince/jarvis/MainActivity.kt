
package com.prince.jarvis

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val JarvisBlack = Color(0xFF050A12)
private val JarvisBlue = Color(0xFF00BFFF)
private val JarvisText = Color(0xFFEAF7FF)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferences = getSharedPreferences(
            "jarvis_settings",
            MODE_PRIVATE
        )

        if (preferences.getBoolean("terms_accepted", false)) {
            ProactiveManager(this).scheduleDailyReminders()
        }

        setContent {
            JarvisTheme {

                var acceptedTerms by remember {
                    mutableStateOf(
                        preferences.getBoolean("terms_accepted", false)
                    )
                }

                var notificationPermissionGranted by remember {
                    mutableStateOf(
                        NotificationPermissionManager.hasPermission(
                            this@MainActivity
                        )
                    )
                }

                val notificationPermissionLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        notificationPermissionGranted = granted

                        if (granted && acceptedTerms) {
                            ProactiveManager(this@MainActivity)
                                .scheduleDailyReminders()
                        }
                    }

                fun requestNotificationPermission() {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        !notificationPermissionGranted
                    ) {
                        notificationPermissionLauncher.launch(
                            android.Manifest.permission.POST_NOTIFICATIONS
                        )
                    }
                }

                if (!acceptedTerms) {
                    TermsScreen(
                        onAccept = {
                            preferences.edit()
                                .putBoolean("terms_accepted", true)
                                .apply()

                            acceptedTerms = true

                            ProactiveManager(this@MainActivity)
                                .scheduleDailyReminders()

                            requestNotificationPermission()
                        },
                        onDecline = {
                            finish()
                        }
                    )
                } else {
                    JarvisHomeScreen(
                        notificationPermissionGranted =
                            notificationPermissionGranted,
                        onEnableNotifications = {
                            requestNotificationPermission()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun JarvisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = JarvisBlue,
            background = JarvisBlack,
            surface = Color(0xFF101B2A),
            onBackground = JarvisText,
            onSurface = JarvisText
        ),
        content = content
    )
}

@Composable
private fun JarvisHomeScreen(
    notificationPermissionGranted: Boolean,
    onEnableNotifications: () -> Unit
) {
    val context = LocalContext.current

    var status by remember {
        mutableStateOf("Systems online")
    }

    val commandProcessor = remember {
        CommandProcessor()
    }

    fun speakResponse(message: String) {
        val serviceIntent = Intent(
            context,
            JarvisService::class.java
        ).apply {
            action = JarvisService.ACTION_SPEAK
            putExtra(
                JarvisService.EXTRA_TEXT,
                message
            )
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (exception: Exception) {
            status = "Unable to start JARVIS voice service."
        }
    }

    val voiceManager = remember(context) {
        VoiceRecognitionManager(
            context = context,
            onResult = { spokenText ->
                val response = commandProcessor.process(spokenText)

                status = "You: $spokenText\nJARVIS: $response"

                speakResponse(response)
            },
            onError = { errorMessage ->
                status = errorMessage
            }
        )
    }

    DisposableEffect(voiceManager) {
        onDispose {
            voiceManager.destroy()
        }
    }

    val microphonePermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                status = "Listening to Boss..."
                voiceManager.startListening()
            } else {
                status = "Microphone permission is required."
            }
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF07182B),
                        JarvisBlack,
                        Color(0xFF02050A)
                    )
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "J.A.R.V.I.S.",
                color = JarvisBlue,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp
            )

            Text(
                text = "JUST A RATHER VERY INTELLIGENT SYSTEM",
                color = Color.LightGray,
                fontSize = 9.sp,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .size(190.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF176B9B),
                                Color(0xFF09243B),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(0xFFB8F2FF),
                                    JarvisBlue,
                                    Color(0xFF075078)
                                )
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .background(
                                Color(0xFF061421),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "J",
                            color = JarvisBlue,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Good evening, Boss.",
                color = JarvisText,
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = status,
                color = JarvisBlue,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            if (!notificationPermissionGranted) {
                OutlinedButton(
                    onClick = onEnableNotifications,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = "ENABLE NOTIFICATIONS",
                        color = JarvisBlue,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    speakResponse(
                        "Hello, Boss. JARVIS systems are online. How may I assist you?"
                    )
                    status = "JARVIS greeting requested."
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF073B5B)
                )
            ) {
                Text(
                    text = "ACTIVATE JARVIS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    microphonePermissionLauncher.launch(
                        android.Manifest.permission.RECORD_AUDIO
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "TALK TO JARVIS",
                    color = JarvisBlue,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "DEVELOPED BY PRINCE CRISTOPHER RAFON",
                color = Color.Gray,
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

