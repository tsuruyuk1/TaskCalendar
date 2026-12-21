package ru.chernyavskiy.taskcalendar

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class DayCount(val date: String, val total: Int)

@Dao
interface TaskDao {
    @Insert suspend fun insert(task: Task): Long
    @Update suspend fun update(task: Task)
    @Delete suspend fun delete(task: Task)
    @Query("SELECT * FROM tasks WHERE id=:id") suspend fun find(id: Long): Task?
    @Query("SELECT * FROM tasks ORDER BY date,time,id") fun all(): Flow<List<Task>>
    @Query("SELECT * FROM tasks WHERE date=:date ORDER BY time,id") fun day(date: String): Flow<List<Task>>
    @Query("SELECT date, COUNT(*) AS total FROM tasks WHERE substr(date,1,7)=:month GROUP BY date")
    fun counts(month: String): Flow<List<DayCount>>
}

@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tasks(): TaskDao
}
