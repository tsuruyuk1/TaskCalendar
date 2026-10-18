package ru.university.taskcalendar.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.university.taskcalendar.R
import ru.university.taskcalendar.data.Task
import ru.university.taskcalendar.util.displayDateTime

/**
 * ListAdapter — адаптер, который сам хранит список и при submitList() сравнивает старый и
 * новый списки через DiffUtil: обновляются только изменившиеся элементы, с анимацией.
 */
class TaskAdapter(
    private val onItemClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val status: ImageView = itemView.findViewById(R.id.ivStatus)
        val title: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val date: TextView = itemView.findViewById(R.id.tvTaskDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)

        holder.title.text = task.title
        holder.date.text = task.displayDateTime()

        if (task.isDone) {
            holder.status.setImageResource(R.drawable.ic_status_done)
            holder.status.contentDescription = holder.itemView.context.getString(R.string.status_done)
            holder.title.paintFlags = holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.status.setImageResource(R.drawable.ic_status_pending)
            holder.status.contentDescription = holder.itemView.context.getString(R.string.status_pending)
            holder.title.paintFlags = holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.itemView.setOnClickListener { onItemClick(task) }
    }
}

/** Правила сравнения для DiffUtil. */
class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {

    /** Это одна и та же задача? (сравниваем id) */
    override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean =
        oldItem.id == newItem.id

    /** Содержимое не изменилось? (data class сравнивает все поля) */
    override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean =
        oldItem == newItem
}
