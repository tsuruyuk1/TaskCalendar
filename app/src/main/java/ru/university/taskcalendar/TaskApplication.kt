package ru.university.taskcalendar

import android.app.Application
import ru.university.taskcalendar.data.AppDatabase
import ru.university.taskcalendar.data.TaskRepository

/**
 * Класс Application создаётся один раз при запуске процесса приложения и живёт, пока живёт приложение.
 * Здесь удобно держать общие объекты: базу данных и репозиторий.
 * by lazy — создаются при первом обращении, а не сразу при старте.
 */
class TaskApplication : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { TaskRepository(database.taskDao()) }
}
