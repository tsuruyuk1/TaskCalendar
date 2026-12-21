package ru.chernyavskiy.taskcalendar

import android.app.Application
import androidx.room.Room

class CalendarApp : Application() {
    val reminders by lazy { Reminders(this) }
    override fun onCreate() {
        super.onCreate()
        applyTheme(getSharedPreferences("prefs", MODE_PRIVATE).getInt("theme", 0))
        reminders
    }
    // Один экземпляр базы на весь процесс, включая фоновые приёмники.
    val repository by lazy {
        TaskRepository(Room.databaseBuilder(this, AppDatabase::class.java, "calendar.db").build(), reminders)
    }
}

fun applyTheme(index: Int) = androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
    intArrayOf(-1, 1, 2)[index]
)
