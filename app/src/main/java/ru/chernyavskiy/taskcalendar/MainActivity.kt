package ru.chernyavskiy.taskcalendar

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.*
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import ru.chernyavskiy.taskcalendar.databinding.*
import java.time.*

class MainActivity : AppCompatActivity() {
    private val vm by viewModels<TaskViewModel>()
    private lateinit var ui: MainBinding
    private val items = TaskAdapter({ edit(it.id) }, { vm.updateTask(it) })
    private val selected get() = LocalDate.parse(vm.date.value)
    private fun select(day: LocalDate) { vm.state["selected"] = day.toString() }
    private fun edit(id: Long) {
        startActivity(Intent(this, AddEditTaskActivity::class.java)
            .putExtra("id", id).putExtra("date", if (vm.page.value == 0) vm.date.value else LocalDate.now().toString()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = MainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        settings()
        if (savedInstanceState == null) vm.restoreReminders()
        val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
        if (android.os.Build.VERSION.SDK_INT >= 33 && !prefs.contains("asked")) {
            prefs.edit().putBoolean("asked", true).apply()
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        with(ui) {
            tasks.layoutManager = LinearLayoutManager(this@MainActivity)
            tasks.adapter = items
            tasks.enableDelete(items) { vm.deleteTask(it) }
            add.setOnClickListener { edit(0) }
            prev.setOnClickListener { select(selected.minusMonths(1)) }
            next.setOnClickListener { select(selected.plusMonths(1)) }
            today.setOnClickListener { select(LocalDate.now()) }
            nav.setOnItemSelectedListener {
                vm.state["page"] = when (it.itemId) { R.id.calendar -> 0; R.id.list -> 1; else -> 2 }
                scroll.scrollTo(0, 0)
                true
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { combine(vm.date, vm.counts) { d, c -> d to c }.collect { (d, c) ->
                    ui.showMonth(LocalDate.parse(d), c, ::select)
                } }
                launch { vm.page.collect { page ->
                    ui.contentBox.isVisible = page != 2
                    ui.preferences.isVisible = page == 2
                    ui.add.isVisible = page != 2
                    ui.calendarBox.isVisible = page == 0
                    ui.today.isVisible = page == 0
                    ui.heading.setText(if (page == 0) R.string.calendar else R.string.list)
                } }
                launch { vm.tasks.collect { draw(it) } }
            }
        }
    }

    private val export = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) processFile {
            val text = Backup.encode(vm.repo.all.first())
            checkNotNull(contentResolver.openOutputStream(uri, "wt")).bufferedWriter().use { it.write(text) }
            getString(R.string.exported)
        }
    }
    private val load = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) processFile {
            val text = checkNotNull(contentResolver.openInputStream(uri)).bufferedReader().use { input ->
                buildString {
                    val chunk = CharArray(8192)
                    while (true) {
                        val n = input.read(chunk)
                        if (n < 0) break
                        append(chunk, 0, n)
                        require(length <= 24_000_000)
                    }
                }
            }
            getString(R.string.imported, vm.repo.restore(Backup.decode(text)))
        }
    }
    private fun processFile(operation: suspend () -> String) = lifecycleScope.launch {
        val message = try { withContext(Dispatchers.IO) { operation() } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { getString(R.string.error_file) }
        android.widget.Toast.makeText(this@MainActivity, message, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun settings() = with(ui) {
        val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
        theme.setSelection(prefs.getInt("theme", 0))
        theme.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, v: android.view.View?, pos: Int, id: Long) {
                prefs.edit().putInt("theme", pos).apply()
                applyTheme(pos)
            }
        }
        exportFile.setOnClickListener { export.launch("tasks.json") }
        importFile.setOnClickListener { load.launch(arrayOf("application/json", "text/plain")) }
        about.setOnClickListener {
            dialog().setTitle(R.string.app_name).setMessage(R.string.about_text)
                .setPositiveButton(android.R.string.ok, null).show()
        }
        exact.setOnClickListener {
            val d = dialog().setMessage(R.string.alarm_info).setPositiveButton(R.string.notifications) { _, _ ->
                startActivity(Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName))
            }
            if (android.os.Build.VERSION.SDK_INT >= 31) d.setNeutralButton(R.string.alarms) { _, _ ->
                startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    android.net.Uri.parse("package:$packageName")))
            }
            d.show()
        }
        search.setQuery(vm.state.get<String>("query"), false)
        search.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String): Boolean { search.clearFocus(); return true }
            override fun onQueryTextChange(q: String): Boolean {
                vm.state["query"] = q
                draw(vm.tasks.value)
                return true
            }
        })
        filter.setOnClickListener {
            val options = OptionsBinding.inflate(layoutInflater)
            val keys = mapOf("group" to options.group, "sort" to options.sort, "status" to options.status)
            keys.forEach { (key, spinner) -> spinner.setSelection(vm.state.get<Int>(key) ?: 0) }
            dialog().setTitle(R.string.filter).setView(options.root)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    keys.forEach { (key, spinner) -> vm.state[key] = spinner.selectedItemPosition }
                    draw(vm.tasks.value)
                }.setNegativeButton(R.string.cancel, null).show()
        }
    }

    private fun dialog() = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)

    private fun draw(list: List<Task>) = with(ui) {
        val done = list.count { it.isDone }
        summary.text = getString(R.string.summary, done, list.size, list.size - done)
        bar.setProgressCompat(100 * done / list.size.coerceAtLeast(1), true)
        val shown = list.filtered(vm.state["query"] ?: "", vm.state["group"] ?: 0,
            vm.state["status"] ?: 0, vm.state["sort"] ?: 0)
        items.submitList(shown)
        empty.setText(if (list.isEmpty()) R.string.empty else R.string.missing)
        empty.isVisible = shown.isEmpty()
        filter.isSelected = shown.size != list.size
    }
}
