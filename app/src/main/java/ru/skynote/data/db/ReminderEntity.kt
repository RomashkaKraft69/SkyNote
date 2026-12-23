package ru.skynote.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val noteId: Long? = null,
    val timeMillis: Long,
    val repeatType: String = "ONCE",
    val soundUri: String? = null,
    val isDone: Boolean = false
)