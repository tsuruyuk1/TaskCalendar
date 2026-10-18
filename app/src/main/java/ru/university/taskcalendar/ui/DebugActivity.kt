package ru.university.taskcalendar.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import ru.university.taskcalendar.R
import ru.university.taskcalendar.data.Task
import ru.university.taskcalendar.util.displayDateTime
import java.time.LocalDate

/**
 * Отладочный экран: проверка операций через ViewModel.
 * Список обновляется сам, потому что экран подписан на viewModel.tasks.
 * Результаты пишутся в Logcat (тег "TaskDb").
 */
class DebugActivity : UpNavigationActivity() {

    private val viewModel: TaskViewModel by viewModels()
    private lateinit var tvOutput: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_debug)
        enableUpNavigation()

        tvOutput = findViewById(R.id.tvOutput)

        viewModel.tasks.observe(this) { tasks -> showTasks(tasks) }

        findViewById<View>(R.id.btnAdd).setOnClickListener { addSamples() }
        findViewById<View>(R.id.btnRead).setOnClickListener { logCurrentList() }
        findViewById<View>(R.id.btnUpdate).setOnClickListener { toggleFirst() }
        findViewById<View>(R.id.btnDeleteFirst).setOnClickListener { deleteFirst() }
        findViewById<View>(R.id.btnClear).setOnClickListener { viewModel.deleteAllTasks() }
    }

    private fun addSamples() {
        createSampleTasks().forEach { viewModel.addTask(it) }
        Log.d(TAG, "INSERT: отправлено на добавление 5 задач")
    }

    private fun toggleFirst() {
        val first = viewModel.tasks.value?.firstOrNull()
        if (first == null) {
            Log.d(TAG, "UPDATE: в базе нет задач")
            return
        }
        viewModel.updateTask(first.copy(isDone = !first.isDone))
        Log.d(TAG, "UPDATE: задача #${first.id} — isDone теперь ${!first.isDone}")
    }

    private fun deleteFirst() {
        val first = viewModel.tasks.value?.firstOrNull()
        if (first == null) {
            Log.d(TAG, "DELETE: в базе нет задач")
            return
        }
        viewModel.deleteTask(first)
        Log.d(TAG, "DELETE: задача #${first.id}")
    }

    private fun logCurrentList() {
        val tasks = viewModel.tasks.value.orEmpty()
        Log.d(TAG, "СПИСОК: в базе ${tasks.size} задач")
        tasks.forEach { Log.d(TAG, "   $it") }
    }

    private fun showTasks(tasks: List<Task>) {
        val today = LocalDate.now().toString()
        val todayCount = tasks.count { it.date == today }
        Log.d(TAG, "observe: задач ${tasks.size}, на сегодня $todayCount")

        tvOutput.text =
            if (tasks.isEmpty()) {
                getString(R.string.debug_empty)
            } else {
                getString(R.string.debug_summary, tasks.size, todayCount) + "\n\n" +
                    tasks.joinToString("\n\n") {
                        "#${it.id} ${if (it.isDone) "[x]" else "[ ]"} ${it.title}\n    ${it.displayDateTime()}"
                    }
            }
    }

    private fun createSampleTasks(): List<Task> {
        val today = LocalDate.now()
        return listOf(
            Task(title = "Сдать лабораторную по Kotlin", description = "Закончить отчёт и загрузить проект в репозиторий.",
                date = today.toString(), time = "18:00"),
            Task(title = "Купить продукты", description = "Молоко, хлеб, яйца, фрукты.",
                date = today.toString(), time = "19:30"),
            Task(title = "Подготовиться к семинару", description = "Прочитать главу про жизненный цикл Activity.",
                date = today.plusDays(1).toString(), time = "10:00"),
            Task(title = "Сходить в спортзал", date = today.plusDays(2).toString(), time = "19:00"),
            Task(title = "Оплатить интернет", description = "Не забыть до конца недели.",
                date = today.plusDays(5).toString())
        )
    }

    private companion object {
        const val TAG = "TaskDb"
    }
}
