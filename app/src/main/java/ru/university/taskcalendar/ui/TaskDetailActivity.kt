package ru.university.taskcalendar.ui

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import ru.university.taskcalendar.R
import ru.university.taskcalendar.util.displayDateTime

/** Экран деталей задачи. Получает id через Intent, остальное — через ViewModel. */
class TaskDetailActivity : UpNavigationActivity() {

    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)
        enableUpNavigation()

        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        viewModel.selectTask(taskId)

        viewModel.selectedTask.observe(this) { task ->
            if (task == null) {
                Toast.makeText(this, R.string.task_not_found, Toast.LENGTH_SHORT).show()
                finish()
                return@observe
            }
            findViewById<TextView>(R.id.tvDetailTitle).text = task.title
            findViewById<TextView>(R.id.tvDetailDate).text =
                getString(R.string.detail_date, task.displayDateTime())
            findViewById<TextView>(R.id.tvDetailStatus).setText(
                if (task.isDone) R.string.status_done else R.string.status_pending
            )
            findViewById<TextView>(R.id.tvDetailDescription).text =
                task.description.ifBlank { getString(R.string.no_description) }
        }
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
