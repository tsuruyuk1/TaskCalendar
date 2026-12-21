package ru.chernyavskiy.taskcalendar

class TaskRepository(private val db: AppDatabase, private val reminders: Reminders) {
    private val dao = db.tasks()
    val all = dao.all()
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
