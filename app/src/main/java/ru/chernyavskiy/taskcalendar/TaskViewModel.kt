package ru.chernyavskiy.taskcalendar

import android.app.Application
import androidx.lifecycle.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.*

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TaskViewModel(app: Application, val state: SavedStateHandle) : AndroidViewModel(app) {
    val repo = (app as CalendarApp).repository
    val date = state.getStateFlow("selected", LocalDate.now().toString())
    val page = state.getStateFlow("page", 0)
    val tasks = combine(page, date) { p, d -> if (p == 1) "" else d }
        .distinctUntilChanged().flatMapLatest { if (it.isEmpty()) repo.all else repo.day(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val counts = date.map { it.take(7) }.distinctUntilChanged().flatMapLatest(repo::counts)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    // После принудительной остановки Android снимает сигналы до следующего запуска.
    fun restoreReminders() = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
        repo.restoreReminders()
    }
    fun addTask(task: Task, done: () -> Unit) = updateTask(task.copy(id = 0), done)
    fun updateTask(task: Task, done: () -> Unit = {}) = viewModelScope.launch {
        repo.save(task)
        done()
    }
    fun deleteTask(task: Task) = viewModelScope.launch { repo.delete(task) }
    suspend fun find(id: Long) = repo.find(id)
}
