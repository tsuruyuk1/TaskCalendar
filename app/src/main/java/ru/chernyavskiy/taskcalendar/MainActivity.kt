package ru.chernyavskiy.taskcalendar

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
        val adapter = TaskAdapter({ edit(it.id) }, {})
        ui.tasks.layoutManager = LinearLayoutManager(this)
        ui.tasks.adapter = adapter
        ui.add.setOnClickListener { edit(0) }
        adapter.submitList(getString(R.string.sample).lines().mapIndexed { i, t ->
            Task(i+1L, t, date = java.time.LocalDate.now().toString())
        })
    }
}
class AddEditTaskActivity : AppCompatActivity()
