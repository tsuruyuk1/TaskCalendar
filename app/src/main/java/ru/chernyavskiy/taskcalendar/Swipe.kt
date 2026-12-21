package ru.chernyavskiy.taskcalendar

import androidx.recyclerview.widget.*
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun RecyclerView.enableDelete(adapter: TaskAdapter, delete: (Task) -> Unit) {
    ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
        override fun onMove(v: RecyclerView, a: RecyclerView.ViewHolder, b: RecyclerView.ViewHolder) = false
        override fun onSwiped(holder: RecyclerView.ViewHolder, direction: Int) {
            val position = holder.bindingAdapterPosition
            val task = adapter.currentList.getOrNull(position) ?: return
            adapter.notifyItemChanged(position)
            MaterialAlertDialogBuilder(context)
                .setTitle(context.getString(R.string.remove, task.title))
                .setPositiveButton(R.string.delete) { _, _ -> delete(task) }
                .setNegativeButton(android.R.string.cancel, null).show()
        }
    }).attachToRecyclerView(this)
}
