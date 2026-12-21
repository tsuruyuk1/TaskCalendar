package ru.chernyavskiy.taskcalendar

class TaskRepository(private val db: AppDatabase) {
    private val dao = db.tasks()
    val all = dao.all()
    fun day(date: String) = dao.day(date)
    fun counts(month: String) = dao.counts(month)
    suspend fun find(id: Long) = dao.find(id)
    suspend fun save(task: Task) {
        if (task.id == 0L) dao.insert(task) else dao.update(task)
    }
    suspend fun delete(task: Task) = dao.delete(task)
}
