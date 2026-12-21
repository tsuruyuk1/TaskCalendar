package ru.chernyavskiy.taskcalendar

data class Task(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val date: String,
    val time: String = "",
    val isDone: Boolean = false,
    val category: Int = 0,
    val priority: Int = 1
)
