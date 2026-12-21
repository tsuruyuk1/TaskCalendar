package ru.chernyavskiy.taskcalendar

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.widget.GridLayout
import com.google.android.material.color.MaterialColors
import ru.chernyavskiy.taskcalendar.databinding.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

fun MainBinding.showMonth(date: LocalDate, counts: List<DayCount>, select: (LocalDate) -> Unit) {
    val context = grid.context
    val accent = MaterialColors.getColor(grid, androidx.appcompat.R.attr.colorPrimary)
    val today = LocalDate.now()
    val first = date.withDayOfMonth(1)
    val totals = counts.associate { it.date to it.total }
    month.text = date.format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale("ru"))).replaceFirstChar { it.uppercase() }
    grid.removeAllViews()
    fun cell(text: String, day: LocalDate? = null) {
        val v = DayBinding.inflate(LayoutInflater.from(context), grid, false).root
        val params = v.layoutParams as GridLayout.LayoutParams
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        grid.addView(v, params)
        v.text = text
        if (day == null) {
            v.alpha = 0.6f
            return
        }
        val count = totals[day.toString()] ?: 0
        v.contentDescription = context.getString(R.string.day_count, day.format(displayDate), count)
        v.setOnClickListener { select(day) }
        if (day == date || day == today) {
            v.background = GradientDrawable().apply {
                cornerRadius = context.resources.getDimension(R.dimen.size_16dp)
                if (day == date) setColor(accent) else setStroke(3, accent)
            }
            if (day == date) v.setTextColor(MaterialColors.getColor(grid, com.google.android.material.R.attr.colorOnPrimary))
        }
        if (count > 0) {
            v.paint.isFakeBoldText = true
            v.paint.isUnderlineText = true
        }
    }
    context.resources.getStringArray(R.array.week).forEach { cell(it) }
    repeat(first.dayOfWeek.value - 1) { cell("") }
    for (n in 1..date.lengthOfMonth()) cell(n.toString(), date.withDayOfMonth(n))
}
