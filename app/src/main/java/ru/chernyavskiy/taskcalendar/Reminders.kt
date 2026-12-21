package ru.chernyavskiy.taskcalendar

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.time.*

fun Task.trigger(): Long? = if (isDone || time.isBlank()) null else
    LocalDateTime.parse("${date}T$time").atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

class Reminders(private val app: CalendarApp) {
    private val alarms = app.getSystemService(AlarmManager::class.java)
    private val messages = app.getSystemService(NotificationManager::class.java)
    private val channel = "tasks"

    init {
        messages.createNotificationChannel(NotificationChannel(channel, app.getString(R.string.exact),
            NotificationManager.IMPORTANCE_HIGH))
    }

    private fun pending(id: Long, at: Long) = PendingIntent.getBroadcast(app, 0,
        Intent(app, ReminderReceiver::class.java).setData(Uri.parse("taskcalendar://alarm/$id"))
            .putExtra("at", at), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    fun cancel(id: Long) {
        alarms.cancel(pending(id, 0))
        messages.cancel(id.toString(), 1)
    }

    fun schedule(task: Task) {
        val at = task.trigger() ?: return
        if (at <= System.currentTimeMillis()) return
        val signal = pending(task.id, at)
        if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()) {
            try {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, signal)
                return
            } catch (_: SecurityException) {
                // Доступ мог измениться между проверкой и вызовом.
            }
        }
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, signal)
    }

    fun show(task: Task) {
        if (Build.VERSION.SDK_INT >= 33 && app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return
        val open = PendingIntent.getActivity(app, task.id.toInt(),
            Intent(app, AddEditTaskActivity::class.java).putExtra("id", task.id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        messages.notify(task.id.toString(), 1, NotificationCompat.Builder(app, channel)
            .setSmallIcon(R.drawable.calendar).setContentTitle(task.title)
            .setContentText(task.description.ifEmpty { task.time }).setContentIntent(open)
            .setAutoCancel(true).build())
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as CalendarApp
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val id = intent.data?.lastPathSegment?.toLongOrNull()
                if (id == null) {
                    app.repository.all.first().forEach(app.reminders::schedule)
                } else {
                    val task = app.repository.find(id) ?: return@launch
                    // Игнорируем устаревший сигнал после переноса времени.
                    if (task.trigger() == intent.getLongExtra("at", 0)) app.reminders.show(task)
                }
            } finally { result.finish() }
        }
    }
}
