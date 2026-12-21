package ru.chernyavskiy.taskcalendar

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.*
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import ru.chernyavskiy.taskcalendar.databinding.*
import java.time.*

class MainActivity : AppCompatActivity() {
    private val vm by viewModels<TaskViewModel>()
    private lateinit var ui: MainBinding
    private val items = TaskAdapter({ edit(it.id) }, { vm.updateTask(it) })
    private val selected get() = LocalDate.parse(vm.date.value)
    private fun select(day: LocalDate) { vm.state["selected"] = day.toString() }
    private fun edit(id: Long) {
        startActivity(Intent(this, AddEditTaskActivity::class.java)
            .putExtra("id", id).putExtra("date", if (vm.page.value == 0) vm.date.value else LocalDate.now().toString()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = MainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
        if (android.os.Build.VERSION.SDK_INT >= 33 && !prefs.contains("asked")) {
            prefs.edit().putBoolean("asked", true).apply()
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        with(ui) {
            tasks.layoutManager = LinearLayoutManager(this@MainActivity)
            tasks.adapter = items
            tasks.enableDelete(items) { vm.deleteTask(it) }
            add.setOnClickListener { edit(0) }
            prev.setOnClickListener { select(selected.minusMonths(1)) }
            next.setOnClickListener { select(selected.plusMonths(1)) }
            today.setOnClickListener { select(LocalDate.now()) }
            nav.setOnItemSelectedListener {
                vm.state["page"] = when (it.itemId) { R.id.calendar -> 0; R.id.list -> 1; else -> 2 }
                scroll.scrollTo(0, 0)
                true
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { combine(vm.date, vm.counts) { d, c -> d to c }.collect { (d, c) ->
                    ui.showMonth(LocalDate.parse(d), c, ::select)
                } }
                launch { vm.page.collect { page ->
                    ui.contentBox.isVisible = page != 2
                    ui.preferences.isVisible = page == 2
                    ui.add.isVisible = page != 2
                    ui.calendarBox.isVisible = page == 0
                    ui.today.isVisible = page == 0
                    ui.heading.setText(if (page == 0) R.string.calendar else R.string.list)
                } }
                launch { vm.tasks.collect { draw(it) } }
            }
        }
    }

    private fun draw(list: List<Task>) = with(ui) {
        val done = list.count { it.isDone }
        summary.text = getString(R.string.summary, done, list.size, list.size - done)
        bar.setProgressCompat(100 * done / list.size.coerceAtLeast(1), true)
        items.submitList(list)
        empty.isVisible = list.isEmpty()
    }
}
