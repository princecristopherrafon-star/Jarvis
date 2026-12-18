
package com.prince.jarvis

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TermsScreen(
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val background = Color(0xFF050A12)
    val blue = Color(0xFF00BFFF)
    val white = Color(0xFFEAF7FF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "J.A.R.V.I.S.",
            color = blue,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 5.sp
        )

        Text(
            text = "TERMS AND CONDITIONS",
            color = white,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Welcome, Boss.",
            color = blue,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF101B2A)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                TermSection(
                    "1. Purpose",
                    "JARVIS is a personal Android assistant designed to help you interact with supported phone features using voice and on-screen commands."
                )

                TermSection(
                    "2. Permissions",
                    "Some features require microphone, notification, contacts, camera, phone, or other Android permissions. You decide which permissions to grant. Features requiring denied permissions may not work."
                )

                TermSection(
                    "3. Privacy",
                    "JARVIS should only access information needed for a feature you enable. Notification content, contacts, and other personal information must be handled carefully. Do not share sensitive information unnecessarily."
                )

                TermSection(
                    "4. Voice and Background Services",
                    "Voice recognition and background listening depend on Android restrictions, device settings, battery optimization, and available services. Continuous listening is not guaranteed."
                )

                TermSection(
                    "5. Messages and Calls",
                    "Review messages and recipients before sending. Calls and messages may incur charges from your mobile network provider."
                )

                TermSection(
                    "6. Limitations",
                    "JARVIS may misunderstand commands or provide inaccurate responses. Do not rely on it for emergencies, security-critical decisions, or other situations requiring guaranteed accuracy."
                )

                TermSection(
                    "7. Your Responsibility",
                    "Use JARVIS lawfully and respect other people's privacy. You are responsible for the actions you authorize through the app."
                )

                TermSection(
                    "8. Changes",
                    "These terms may be updated as JARVIS develops. Review future versions before continuing to use the application."
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onAccept,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0876A8)
            )
        ) {
            Text(
                "I AGREE",
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onDecline,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("DECLINE", color = white)
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "DEVELOPED BY PRINCE CRISTOPHER RAFON",
            color = Color.Gray,
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun TermSection(
    heading: String,
    description: String
) {
    Column(modifier = Modifier.padding(bottom = 18.dp)) {
        Text(
            text = heading,
            color = Color(0xFF00BFFF),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = description,
            color = Color(0xFFD1DFEA),
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
    }
}
