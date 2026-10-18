package ru.university.taskcalendar.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import ru.university.taskcalendar.R

/**
 * Главный экран (View в MVVM). Отвечает только за отображение:
 * подписывается на данные ViewModel и показывает их. Прямых обращений к базе здесь нет.
 */
class MainActivity : AppCompatActivity() {

    // by viewModels(): ViewModel привязана к этому экрану. При повороте Activity пересоздаётся,
    // а ViewModel остаётся прежней.
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Log.d(TAG, "MainActivity.onCreate (ViewModel: ${viewModel.hashCode()})")

        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)

        val adapter = TaskAdapter { task ->
            val intent = Intent(this, TaskDetailActivity::class.java)
            intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.id)
            startActivity(intent)
        }

        val recyclerView = findViewById<RecyclerView>(R.id.rvTasks)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Подписка: лямбда вызывается при первом получении данных и при каждом изменении таблицы tasks
        viewModel.tasks.observe(this) { tasks ->
            Log.d(TAG, "observe: получено задач — ${tasks.size}")
            adapter.submitList(tasks)
            tvEmpty.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
        }

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            R.id.action_debug -> {
                startActivity(Intent(this, DebugActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }

    private companion object {
        const val TAG = "TaskVM"
    }
}
