
package com.prince.jarvis

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "commands")
data class JarvisCommand(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val phrase: String,
    val action: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "command_history")
data class CommandHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val command: String,
    val response: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface CommandDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommand(command: JarvisCommand): Long

    @Query("SELECT * FROM commands ORDER BY phrase ASC")
    fun getAllCommands(): Flow<List<JarvisCommand>>

    @Query("SELECT * FROM commands WHERE phrase = :phrase LIMIT 1")
    suspend fun findCommand(phrase: String): JarvisCommand?

    @Query("DELETE FROM commands WHERE id = :id")
    suspend fun deleteCommand(id: Int)

    @Query("UPDATE commands SET phrase = :phrase, action = :action WHERE id = :id")
    suspend fun updateCommand(
        id: Int,
        phrase: String,
        action: String
    )

    @Insert
    suspend fun insertHistory(history: CommandHistory)

    @Query("SELECT * FROM command_history ORDER BY timestamp DESC")
    fun getHistory(): Flow<List<CommandHistory>>

    @Query("DELETE FROM command_history")
    suspend fun clearHistory()
}

@Database(
    entities = [
        JarvisCommand::class,
        CommandHistory::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CommandDatabase : RoomDatabase() {

    abstract fun commandDao(): CommandDao

    companion object {
        @Volatile
        private var INSTANCE: CommandDatabase? = null

        fun getDatabase(context: Context): CommandDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CommandDatabase::class.java,
                    "jarvis_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
