package ru.chernyavskiy.taskcalendar

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDateTime

class FiltersTest {
    private val a = Task(title = "Язык", date = "2028-02-29", category = 1)
    private val b = Task(title = "Алгебра", date = "2028-03-01", isDone = true)
    private val tasks = listOf(b, a)
    @Test fun russianSearch() = assertEquals(listOf(a), tasks.filtered("яЗЫК", 2, 1, 0))
    @Test fun status() = assertEquals(listOf(b), tasks.filtered("", 0, 2, 0))
    @Test fun alphabet() = assertEquals(b, tasks.filtered("", 0, 0, 1).first())
    @Test fun date() = assertEquals(a, tasks.filtered("", 0, 0, 0).first())
    @Test fun activeFirst() = assertEquals(a, tasks.filtered("", 0, 0, 2).first())
    @Test fun endOfDay() {
        assertFalse(a.overdue(LocalDateTime.parse("2028-02-29T23:59")))
        assertTrue(a.overdue(LocalDateTime.parse("2028-03-01T00:00")))
    }
    @Test fun noAlarm() {
        assertNull(a.trigger())
        assertNull(b.copy(time = "12:00").trigger())
    }
}
