package ru.chernyavskiy.taskcalendar
import androidx.room.withTransaction
import kotlinx.coroutines.flow.first

class TaskRepository(private val db: AppDatabase, private val reminders: Reminders) {
    private val dao = db.tasks()
    val all = dao.all()
    suspend fun restore(tasks: List<Task>): Int {
        val added = db.withTransaction {
            val existing = all.first().map { it.copy(id = 0) }.toSet()
            tasks.distinct().filterNot { it in existing }.map { it.copy(id = dao.insert(it)) }
        }
        added.forEach(reminders::schedule)
        return added.size
    }
    suspend fun restoreReminders() = all.first().forEach(reminders::schedule)

    fun day(date: String) = dao.day(date)
    fun counts(month: String) = dao.counts(month)
    suspend fun find(id: Long) = dao.find(id)
    suspend fun save(task: Task) {
        val saved = if (task.id == 0L) task.copy(id = dao.insert(task)) else {
            dao.update(task)
            reminders.cancel(task.id)
            task
        }
        reminders.schedule(saved)
    }
    suspend fun delete(task: Task) {
        dao.delete(task)
        reminders.cancel(task.id)
    }
}
