package ru.chernyavskiy.taskcalendar

import androidx.activity.viewModels
import androidx.lifecycle.*
import kotlinx.coroutines.launch
import android.os.Bundle
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ru.chernyavskiy.taskcalendar.databinding.MainBinding

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = MainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        fun edit(id: Long) = startActivity(Intent(this, AddEditTaskActivity::class.java).putExtra("id", id))
        val vm by viewModels<TaskViewModel>()
        val adapter = TaskAdapter({ edit(it.id) }, { vm.updateTask(it) })
        ui.tasks.layoutManager = LinearLayoutManager(this)
        ui.tasks.adapter = adapter
        ui.tasks.enableDelete(adapter) { vm.deleteTask(it) }
        ui.add.setOnClickListener { edit(0) }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { vm.tasks.collect { adapter.submitList(it) } } }
    }
}
