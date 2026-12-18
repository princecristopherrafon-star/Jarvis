
package com.prince.jarvis

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JarvisViewModel(application: Application) :
    AndroidViewModel(application) {

    private val database = CommandDatabase.getDatabase(application)
    private val dao = database.commandDao()

    val commands: StateFlow<List<JarvisCommand>> =
        dao.getAllCommands().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val history: StateFlow<List<CommandHistory>> =
        dao.getHistory().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun teachCommand(phrase: String, action: String) {
        if (phrase.isBlank() || action.isBlank()) return

        viewModelScope.launch {
            dao.insertCommand(
                JarvisCommand(
                    phrase = phrase.trim().lowercase(),
                    action = action.trim()
                )
            )
        }
    }

    fun updateCommand(id: Int, phrase: String, action: String) {
        if (phrase.isBlank() || action.isBlank()) return

        viewModelScope.launch {
            dao.updateCommand(
                id = id,
                phrase = phrase.trim().lowercase(),
                action = action.trim()
            )
        }
    }

    fun deleteCommand(id: Int) {
        viewModelScope.launch {
            dao.deleteCommand(id)
        }
    }

    suspend fun findCommand(phrase: String): JarvisCommand? {
        return dao.findCommand(phrase.trim().lowercase())
    }

    fun saveHistory(command: String, response: String) {
        viewModelScope.launch {
            dao.insertHistory(
                CommandHistory(
                    command = command,
                    response = response
                )
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            dao.clearHistory()
        }
    }
}
