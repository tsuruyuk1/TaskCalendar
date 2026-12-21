package ru.chernyavskiy.taskcalendar

import android.app.*
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ru.chernyavskiy.taskcalendar.databinding.EditorBinding
import java.time.*
import java.time.format.DateTimeFormatter

val displayDate: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

class AddEditTaskActivity : AppCompatActivity() {
    private val vm by viewModels<TaskViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = EditorBinding.inflate(layoutInflater)
        setContentView(ui.root)
        val id = intent.getLongExtra("id", 0)
        var day = LocalDate.parse(vm.state.get<String>("day") ?: intent.getStringExtra("date") ?: LocalDate.now().toString())
        var hour = vm.state.get<String>("hour").orEmpty()
        fun render() {
            vm.state["day"] = day.toString()
            vm.state["hour"] = hour
            ui.date.text = day.format(displayDate)
            ui.time.text = hour.ifEmpty { getString(R.string.time) }
            ui.clear.isEnabled = hour.isNotEmpty()
        }
        with(ui) {
            heading.setText(if (id == 0L) R.string.add else R.string.edit)
            back.setOnClickListener { finish() }
            render()
            if (vm.state.get<Boolean>("loaded") != true) {
                save.isEnabled = false
                lifecycleScope.launch {
                    if (id > 0) {
                        val t = vm.find(id) ?: return@launch finish()
                        name.setText(t.title)
                        description.setText(t.description)
                        day = LocalDate.parse(t.date)
                        hour = t.time
                        done.isChecked = t.isDone
                        category.setSelection(t.category)
                        priority.setSelection(t.priority)
                    } else priority.setSelection(1)
                    render()
                    vm.state["loaded"] = true
                    save.isEnabled = true
                }
            }
            date.setOnClickListener {
                DatePickerDialog(this@AddEditTaskActivity, { _, y, m, d ->
                    day = LocalDate.of(y, m + 1, d)
                    render()
                }, day.year, day.monthValue - 1, day.dayOfMonth).show()
            }
            time.setOnClickListener {
                val start = if (hour.isEmpty()) LocalTime.now().plusMinutes(5) else LocalTime.parse(hour)
                TimePickerDialog(this@AddEditTaskActivity, { _, h, m ->
                    hour = LocalTime.of(h, m).toString()
                    render()
                }, start.hour, start.minute, true).show()
            }
            clear.setOnClickListener { hour = ""; render() }
            save.setOnClickListener {
                val title = name.text.toString().trim()
                if (title.isBlank()) {
                    name.error = getString(R.string.required)
                    name.requestFocus()
                    return@setOnClickListener
                }
                save.isEnabled = false
                val task = Task(id, title, description.text.toString(), day.toString(), hour,
                    done.isChecked, category.selectedItemPosition, priority.selectedItemPosition)
                if (task.trigger()?.let { it > System.currentTimeMillis() } == true &&
                    (!getSystemService(NotificationManager::class.java).areNotificationsEnabled() ||
                        (android.os.Build.VERSION.SDK_INT >= 31 &&
                            !getSystemService(AlarmManager::class.java).canScheduleExactAlarms()))) {
                    android.widget.Toast.makeText(this@AddEditTaskActivity, R.string.permission_hint,
                        android.widget.Toast.LENGTH_LONG).show()
                }
                if (id == 0L) vm.addTask(task) { finish() } else vm.updateTask(task) { finish() }
            }
        }
    }
}
