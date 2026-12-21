package ru.chernyavskiy.taskcalendar

@androidx.room.Entity(tableName = "tasks")
data class Task(
    @androidx.room.PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val date: String,
    val time: String = "",
    val isDone: Boolean = false,
    val category: Int = 0,
    val priority: Int = 1
)
