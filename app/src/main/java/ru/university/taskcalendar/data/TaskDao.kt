package ru.university.taskcalendar.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object — операции с таблицей tasks.
 *
 * Запросы, возвращающие Flow, НЕ помечаются suspend: Flow сам выполняется в фоне и при каждом
 * изменении таблицы tasks автоматически присылает новый результат (Room следит за таблицей).
 */
@Dao
interface TaskDao {

    @Insert
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    /** Наблюдаемый список всех задач: обновляется сам при любом insert/update/delete. */
    @Query("SELECT * FROM tasks ORDER BY date ASC, time ASC")
    fun getAll(): Flow<List<Task>>

    /** Наблюдаемая одна задача. Если строки с таким id нет — придёт null. */
    @Query("SELECT * FROM tasks WHERE id = :id")
    fun observeById(id: Long): Flow<Task?>

    /** Разовый запрос по дате (понадобится для календаря на этапе 6). */
    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY time ASC")
    suspend fun getByDate(date: String): List<Task>

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()
}
