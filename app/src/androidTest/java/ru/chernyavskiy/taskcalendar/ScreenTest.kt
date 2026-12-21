package ru.chernyavskiy.taskcalendar

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.*
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.*
import org.junit.Assert.*
import java.time.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class ScreenTest {
    private val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as CalendarApp
    private val repo = app.repository
    private val day = LocalDate.now()
    private fun tap(id: Int) = onView(withId(id)).perform(click())

    @Test fun jsonRoundTrip() {
        val tasks = listOf(Task(title = "Защита", date = day.toString(), time = "10:00"))
        assertEquals(tasks, Backup.decode(Backup.encode(tasks)))
        assertTrue(runCatching { Backup.decode(Backup.encode(tasks).replace(day.toString(), "2025-02-29")) }.isFailure)
    }

    @Test fun lifecycleAndForm() {
        val title = "Тест " + System.currentTimeMillis()
        app.getSharedPreferences("prefs", 0).edit().putBoolean("asked", true).apply()
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            tap(R.id.next)
            tap(R.id.prev)
            tap(R.id.today)
            tap(R.id.add)
            onView(withId(R.id.save)).perform(scrollTo(), click())
            onView(withId(R.id.name)).check(matches(hasErrorText(app.getString(R.string.required))))
            onView(withId(R.id.name)).perform(replaceText(title), closeSoftKeyboard())
            onView(withId(R.id.save)).perform(scrollTo(), click())
            Thread.sleep(800)
            screen.recreate()
            Thread.sleep(700)
            onView(withText(title)).perform(scrollTo(), click())
            onView(withId(R.id.name)).perform(replaceText("$title +"), closeSoftKeyboard())
            onView(withId(R.id.save)).perform(scrollTo(), click())
            Thread.sleep(700)
            onView(withText("$title +")).perform(scrollTo(), swipeLeft())
            Thread.sleep(600)
            onView(withText(R.string.delete)).perform(click())
            Thread.sleep(500)
            runBlocking { assertFalse(repo.all.first().any { it.title.startsWith(title) }) }
        }
    }
}
