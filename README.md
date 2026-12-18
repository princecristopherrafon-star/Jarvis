# JARVIS — Android Voice Assistant

**Developed by Prince Cristopher Rafon**  
Kotlin · Jetpack Compose · Room · Android TextToSpeech

JARVIS is a local-first Android assistant starter project. It includes a dark Iron-Man-inspired interface, first-launch terms acceptance, a foreground speech service with a JARVIS wake-word check, local custom commands and command history, a notification listener, battery/storage alerts, and daily proactive prompts.

## Important Android limitations

This project does **not** and cannot obtain unrestricted phone access merely because the user accepts the terms. Android permissions and special-access screens are controlled by Android and must be enabled by the user. Some capabilities vary by Android version, manufacturer, and installed apps.

- **Always-on microphone:** JARVIS starts a microphone foreground service after the user agrees and grants microphone permission while the app is in the foreground. Android 12+ and especially Android 14+ restrict starting microphone foreground services from the background. The OS may stop the service; it is not a guaranteed hotword engine. Speech recognition uses the installed Android recognition provider. `EXTRA_PREFER_OFFLINE` is only a preference, not a guarantee of offline recognition.
- **Notification reader:** enable JARVIS under Android Settings → Notifications → Device & app notifications / Notification access. It can read notification previews exposed by other apps, not private message databases. It cannot guarantee that Messenger, Facebook, TikTok or other apps expose message text. Reading/replying to sensitive notifications requires explicit user interaction and app support.
- **Scheduled prompts:** local inexact alarms are scheduled for 7 AM, 8 AM, 9 PM and 11 PM. Android Doze and vendor battery management can delay or suppress them. The 8 AM summary currently includes battery status and a prompt; unread counts and live weather are not available without additional app-specific integrations and a weather provider.
- **Phone controls:** Android does not allow ordinary apps to silently toggle Wi-Fi/mobile data or bypass Bluetooth, Do Not Disturb, SMS, call, camera, storage, or permission confirmation flows. This starter opens supported settings/panels or third-party apps where appropriate. It does not silently delete files, send messages, or place calls.
- **Male TTS:** JARVIS asks Android TextToSpeech to prefer an installed voice whose metadata/name indicates male. If none is installed, the device's default voice is used.
- **Chat mode:** an offline general-purpose ChatGPT-equivalent model is not included. Unknown phrases return the offline fallback response. Online AI chat requires a separately configured provider/API and network access.

## Open in Android Studio

1. Download or clone this repository.
2. Open Android Studio → **Open** → select the `JARVIS-Android` project folder (the folder containing `settings.gradle.kts`).
3. Allow Android Studio to sync Gradle and install the requested Android SDK platform (API 35) if prompted.
4. Connect an Android phone with USB debugging enabled, or create an emulator.
5. Press **Run**. On first launch, read the terms and tap **I Agree**. Grant microphone and notification permissions.
6. Keep the app in the foreground during the initial start. A persistent notification indicates when the microphone foreground service is active.
7. In the app's About tab, use **Enable Notification Access** and enable JARVIS in Android Settings if you want notification previews read aloud.
8. Review Android battery settings if you want to reduce manufacturer battery restrictions. Do not disable security protections you do not understand.

## Build an APK

In Android Studio choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**. The debug APK is normally written to:

`app/build/outputs/apk/debug/app-debug.apk`

For a release APK, configure a signing key using Android Studio's **Generate Signed Bundle / APK** wizard. Never commit your private signing key or passwords to GitHub.

## Project structure

```text
JARVIS-Android/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── README.md
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        └── java/com/prince/jarvis/
            ├── MainActivity.kt
            ├── JarvisViewModel.kt
            ├── JarvisService.kt
            ├── NotificationListenerService.kt
            ├── BatteryAndStatusMonitor.kt
            ├── ProactiveManager.kt
            ├── CommandDatabase.kt
            └── TermsScreen.kt
```

## Current supported baseline

- First-launch agreement saved in SharedPreferences.
- Compose home, My Commands, History, and About tabs.
- Room persistence for custom command phrases and command history.
- Foreground speech service, best-effort wake-word detection, and Android TTS replies addressing the user as “Boss”.
- App launching for common apps, time/date, opening camera/gallery/files, and relevant system settings panels.
- Notification preview detection after Notification Access is enabled.
- Battery percentage/full-charge and low-storage alerts while the service is active.
- Daily local reminder prompts.

This is a functional starter baseline, not a finished unrestricted JARVIS replacement. Test on your exact Android phone and review all permission prompts before daily use.
