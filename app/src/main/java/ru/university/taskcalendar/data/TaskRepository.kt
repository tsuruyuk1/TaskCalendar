package ru.university.taskcalendar.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository — единственная точка доступа к данным задач.
 * ViewModel знает только про этот класс и ничего не знает о Room и DAO.
 * Если позже понадобится добавить сетевой источник или кэш, менять придётся только репозиторий.
 */
class TaskRepository(private val dao: TaskDao) {

    val allTasks: Flow<List<Task>> = dao.getAll()

    fun observeTask(id: Long): Flow<Task?> = dao.observeById(id)

    suspend fun getTasksByDate(date: String): List<Task> = dao.getByDate(date)

    suspend fun insert(task: Task): Long = dao.insert(task)

    suspend fun update(task: Task) = dao.update(task)

    suspend fun delete(task: Task) = dao.delete(task)

    suspend fun deleteAll() = dao.deleteAll()
}
