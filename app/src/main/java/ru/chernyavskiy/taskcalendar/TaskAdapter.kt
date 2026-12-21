package ru.chernyavskiy.taskcalendar

import android.view.*
import androidx.recyclerview.widget.*
import ru.chernyavskiy.taskcalendar.databinding.TaskItemBinding

class TaskAdapter(val open: (Task) -> Unit, val toggle: (Task) -> Unit) :
    ListAdapter<Task, TaskAdapter.Holder>(object : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(a: Task, b: Task) = a.id == b.id
        override fun areContentsTheSame(a: Task, b: Task) = a == b
    }) {
    class Holder(val ui: TaskItemBinding) : RecyclerView.ViewHolder(ui.root)
    override fun onCreateViewHolder(parent: ViewGroup, type: Int) =
        Holder(TaskItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) = with(holder.ui) {
        val task = getItem(position)
        title.text = task.title
        val ctx = root.context
        val colors = intArrayOf(R.color.personal, R.color.study, R.color.work, R.color.health)
        val late = task.overdue()
        title.paint.isStrikeThruText = task.isDone
        root.alpha = if (task.isDone) 0.72f else 1f
        info.setTextColor(ctx.getColor(if (late) R.color.late else colors[task.category]))
        info.text = ctx.getString(R.string.details, java.time.LocalDate.parse(task.date).format(displayDate),
            task.time, ctx.resources.getStringArray(R.array.category)[task.category],
            ctx.resources.getStringArray(R.array.priority)[task.priority],
            if (late) ctx.getString(R.string.late) else "")
        done.isChecked = task.isDone
        done.contentDescription = task.title
        done.setOnClickListener { toggle(task.copy(isDone = !task.isDone)) }
        root.setOnClickListener { open(task) }
    }
}
