
package com.prince.jarvis

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class VoiceRecognitionManager(
    private val context: Context,
    private val onResult: (String) -> Unit,
    private val onError: (String) -> Unit
) {

    private var speechRecognizer: SpeechRecognizer? = null

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition is not available on this device.")
            return
        }

        try {
            if (speechRecognizer == null) {
                speechRecognizer =
                    SpeechRecognizer.createSpeechRecognizer(context)

                speechRecognizer?.setRecognitionListener(
                    object : RecognitionListener {

                        override fun onReadyForSpeech(params: Bundle?) {
                        }

                        override fun onBeginningOfSpeech() {
                        }

                        override fun onRmsChanged(rmsdB: Float) {
                        }

                        override fun onBufferReceived(buffer: ByteArray?) {
                        }

                        override fun onEndOfSpeech() {
                        }

                        override fun onError(error: Int) {
                            onError(getErrorMessage(error))
                        }

                        override fun onResults(results: Bundle?) {
                            val matches = results?.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION
                            )

                            val spokenText = matches?.firstOrNull()

                            if (!spokenText.isNullOrBlank()) {
                                onResult(spokenText)
                            } else {
                                onError("I didn't catch that, Boss.")
                            }
                        }

                        override fun onPartialResults(
                            partialResults: Bundle?
                        ) {
                        }

                        override fun onEvent(
                            eventType: Int,
                            params: Bundle?
                        ) {
                        }
                    }
                )
            }

            val recognitionIntent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            ).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )

                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "en-US"
                )

                putExtra(
                    RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                    false
                )

                putExtra(
                    RecognizerIntent.EXTRA_MAX_RESULTS,
                    1
                )
            }

            speechRecognizer?.startListening(recognitionIntent)

        } catch (exception: Exception) {
            onError("Unable to start voice recognition.")
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
    }

    fun destroy() {
        speechRecognizer?.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    private fun getErrorMessage(error: Int): String {
        return when (error) {
            SpeechRecognizer.ERROR_AUDIO ->
                "Microphone audio error."

            SpeechRecognizer.ERROR_CLIENT ->
                "Voice recognition was interrupted."

            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                "Microphone permission is required."

            SpeechRecognizer.ERROR_NETWORK ->
                "Network error during voice recognition."

            SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Voice recognition network timed out."

            SpeechRecognizer.ERROR_NO_MATCH ->
                "I didn't understand that, Boss."

            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                "Voice recognition is busy."

            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                "I didn't hear anything."

            else ->
                "Voice recognition failed. Please try again."
        }
    }
}
