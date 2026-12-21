package ru.chernyavskiy.taskcalendar

import java.time.*
import java.text.Collator
import java.util.Locale

fun Task.overdue(now: LocalDateTime = LocalDateTime.now()) = !isDone &&
    LocalDate.parse(date).atTime(if (time.isEmpty()) LocalTime.MAX else LocalTime.parse(time)) < now

fun List<Task>.filtered(query: String, group: Int, status: Int, sort: Int): List<Task> {
    val result = filter {
        it.title.contains(query.trim(), true) && (group == 0 || it.category == group - 1) &&
            when (status) { 1 -> !it.isDone; 2 -> it.isDone; 3 -> it.overdue(); else -> true }
    }
    val alphabet = Collator.getInstance(Locale("ru")).apply { strength = Collator.SECONDARY }
    val chronological = compareBy<Task>({ it.date }, { it.time }, { it.id })
    return result.sortedWith(when (sort) {
        1 -> Comparator { a, b -> alphabet.compare(a.title, b.title) }
        2 -> compareBy<Task> { it.isDone }.then(chronological)
        else -> chronological
    })
}
