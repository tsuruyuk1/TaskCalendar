package ru.chernyavskiy.taskcalendar

import org.json.*
import java.time.*

object Backup {
    fun encode(tasks: List<Task>) = JSONArray().apply {
        tasks.forEach { t ->
            put(JSONObject().put("title", t.title).put("description", t.description)
                .put("date", t.date).put("time", t.time).put("isDone", t.isDone)
                .put("category", t.category).put("priority", t.priority))
        }
    }.toString(2)

    fun decode(text: String): List<Task> {
        val array = JSONArray(text)
        require(array.length() <= 5000)
        return List(array.length()) { i ->
            with(array.getJSONObject(i)) {
                val task = Task(title = getString("title").trim(), description = getString("description"),
                    date = getString("date"), time = getString("time"), isDone = getBoolean("isDone"),
                    category = getInt("category"), priority = getInt("priority"))
                require(task.title.length in 1..120 && task.description.length <= 3000)
                require(task.category in 0..3 && task.priority in 0..2)
                require(task.date.length == 10 && LocalDate.parse(task.date).year in 1..9999)
                require(task.time.isEmpty() || (task.time.length == 5 && LocalTime.parse(task.time).toString() == task.time))
                task
            }
        }
    }
}
