
package com.prince.jarvis

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class CommandProcessor {

    fun process(command: String): String {
        val input = command.trim().lowercase(Locale.getDefault())

        if (input.isBlank()) {
            return "I didn't receive a command, Boss."
        }

        return when {
            input.contains("hello") ||
            input.contains("hi jarvis") ||
            input == "hey" -> {
                "Hello, Boss. How can I help you?"
            }

            input.contains("how are you") -> {
                "All systems are ready, Boss. Thank you for asking."
            }

            input.contains("your name") ||
            input.contains("who are you") -> {
                "I am JARVIS, your personal Android assistant."
            }

            input.contains("time") -> {
                val time = LocalTime.now().format(
                    DateTimeFormatter.ofPattern(
                        "h:mm a",
                        Locale.getDefault()
                    )
                )

                "The current time is $time, Boss."
            }

            input.contains("date") ||
            input.contains("day is it") -> {
                val date = LocalDate.now().format(
                    DateTimeFormatter.ofPattern(
                        "EEEE, MMMM d, yyyy",
                        Locale.getDefault()
                    )
                )

                "Today is $date, Boss."
            }

            input.contains("thank you") ||
            input.contains("thanks") -> {
                "You're welcome, Boss. Always happy to assist."
            }

            input.contains("help") ||
            input.contains("what can you do") -> {
                "You can ask me my name, the current time, today's date, or say hello. More abilities are being developed."
            }

            input.contains("goodbye") ||
            input.contains("bye jarvis") -> {
                "Until next time, Boss."
            }

            else -> {
                "I heard you say: $command. I don't know how to perform that command yet, Boss."
            }
        }
    }
}
