package ru.chernyavskiy.taskcalendar

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RoomTest {
    @Test fun crudAndCounts() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).build()
        try {
            val dao = db.tasks()
            val item = Task(title = "Защита", date = "2028-02-29")
            val id = dao.insert(item)
            val stored = dao.day(item.date).first().single()
            assertEquals(id, stored.id)
            assertEquals(1, dao.counts("2028-02").first().single().total)
            dao.update(stored.copy(isDone = true))
            assertTrue(dao.find(id)!!.isDone)
            dao.delete(stored)
            assertTrue(dao.all().first().isEmpty())
        } finally { db.close() }
    }
}
