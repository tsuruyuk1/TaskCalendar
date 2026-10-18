package ru.university.taskcalendar.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.university.taskcalendar.TaskApplication
import ru.university.taskcalendar.data.Task

/**
 * ViewModel хранит состояние экрана и переживает пересоздание Activity (поворот экрана).
 * Работает только с Repository. Ссылок на View здесь быть не должно.
 *
 * AndroidViewModel нужен, чтобы получить Application (а через него — репозиторий).
 */
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as TaskApplication).repository

    init {
        Log.d(TAG, "TaskViewModel создана")
    }

    /**
     * Список задач для экрана. Flow из Room превращается в LiveData: пока экран виден,
     * данные приходят автоматически. При повороте экрана подписка не пересоздаётся
     * заново (asLiveData держит запрос ещё 5 секунд), поэтому лишнего запроса в базу нет.
     */
    val tasks: LiveData<List<Task>> = repository.allTasks.asLiveData()

    // ---- одна выбранная задача (экран деталей) ----
    private val selectedTaskId = MutableLiveData<Long>()

    /** Меняется каждый раз, когда меняется selectedTaskId, и обновляется при изменении задачи в базе. */
    val selectedTask: LiveData<Task?> = selectedTaskId.switchMap { id ->
        repository.observeTask(id).asLiveData()
    }

    fun selectTask(id: Long) {
        // Если id тот же (например, после поворота) — ничего не делаем
        if (selectedTaskId.value != id) {
            selectedTaskId.value = id
        }
    }

    // ---- операции изменения ----
    // viewModelScope: корутина автоматически отменяется, когда ViewModel уничтожается.
    // Suspend-функции Room сами переключаются на фоновый поток, поэтому Dispatchers.IO здесь не нужен.

    fun addTask(task: Task) {
        viewModelScope.launch { repository.insert(task) }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch { repository.update(task) }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.delete(task) }
    }

    fun deleteAllTasks() {
        viewModelScope.launch { repository.deleteAll() }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "TaskViewModel уничтожена (onCleared)")
    }

    private companion object {
        const val TAG = "TaskVM"
    }
}
