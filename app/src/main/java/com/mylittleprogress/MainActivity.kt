
package com.mylittleprogress

import androidx.activity.ComponentActivity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var database: HabitDatabase
    private lateinit var habitContainer: LinearLayout
    private lateinit var progressText: TextView
    private lateinit var progressBar: TextView

    private val green = Color.rgb(75, 120, 90)
    private val dark = Color.rgb(45, 65, 55)
    private val today: String
        get() = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = HabitDatabase.getDatabase(this)

        createLayout()
        loadHabits()
    }

    private fun createLayout() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 24)
            setBackgroundColor(Color.rgb(248, 248, 244))
        }

        val title = TextView(this).apply {
            text = "My Little Progress"
            textSize = 27f
            setTextColor(dark)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 8)
        }

        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Small steps, meaningful progress."
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
            setPadding(0, 0, 0, 24)
        }

        root.addView(subtitle)

        progressText = TextView(this).apply {
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(dark)
        }

        root.addView(progressText)

        progressBar = TextView(this).apply {
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(green)
            setPadding(0, 12, 0, 20)
        }

        root.addView(progressBar)

        val heading = TextView(this).apply {
            text = "Daily Habits"
            textSize = 20f
            setTextColor(dark)
            setPadding(0, 8, 0, 12)
        }

        root.addView(heading)

        habitContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this)
        scroll.addView(habitContainer)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val addButton = Button(this).apply {
            text = "+ Tambah Habit"
            setOnClickListener {
                showHabitDialog()
            }
        }

        root.addView(addButton)

        val resetButton = Button(this).apply {
            text = "Reset Hari Ini"
            setOnClickListener {
                confirmReset()
            }
        }

        root.addView(resetButton)

        setContentView(root)
    }

    private fun loadHabits() {
        lifecycleScope.launch {
            try {
                val habits = database.habitDao().getActiveHabits()
                val completions =
                    database.habitDao().getCompletionsForDate(today)

                val completedIds = completions
                    .filter { it.completed }
                    .map { it.habitId }
                    .toSet()

                updateUI(habits, completedIds)

            } catch (e: Exception) {
                showMessage("Gagal memuat habit: ${e.message}")
            }
        }
    }

    private fun updateUI(
        habits: List<Habit>,
        completedIds: Set<Long>
    ) {

        val total = habits.size
        val completed = completedIds.size

        val percentage = if (total > 0) {
            completed * 100 / total
        } else {
            0
        }

        progressText.text =
            "Progress Hari Ini: $percentage%"

        progressBar.text =
            "${"■".repeat(completed)}${"□".repeat(total - completed)}"

        habitContainer.removeAllViews()

        if (habits.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Belum ada habit. Tambahkan kebiasaan pertamamu!"
                textSize = 15f
                setTextColor(Color.GRAY)
                setPadding(8, 24, 8, 24)
            }

            habitContainer.addView(empty)
        }

        habits.forEach { habit ->

            val isDone = habit.id in completedIds

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(8, 6, 8, 6)
                setBackgroundColor(
                    if (isDone) Color.rgb(225, 238, 226)
                    else Color.WHITE
                )
            }

            val checkButton = Button(this).apply {
                text = if (isDone) "✓" else "○"
                textSize = 18f
                isAllCaps = false
                setTextColor(if (isDone) green else dark)
                setOnClickListener {
                    toggleHabit(habit, isDone)
                }
            }

            item.addView(
                checkButton,
                LinearLayout.LayoutParams(
                    55,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            val name = TextView(this).apply {
                text = habit.name
                textSize = 16f
                setTextColor(dark)
                setPadding(8, 8, 8, 8)
                setOnClickListener {
                    showHabitDialog(habit)
                }
            }

            item.addView(
                name,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            val menu = Button(this).apply {
                text = "⋮"
                textSize = 20f
                isAllCaps = false
                setOnClickListener {
                    showHabitMenu(habit)
                }
            }

            item.addView(menu)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 6, 0, 6)

            habitContainer.addView(item, params)
        }
    }

    private fun toggleHabit(
        habit: Habit,
        currentlyDone: Boolean
    ) {
        lifecycleScope.launch {
            try {
                if (currentlyDone) {
                    database.habitDao().deleteCompletion(
                        habit.id,
                        today
                    )
                } else {
                    database.habitDao().insertCompletion(
                        HabitCompletion(
                            habitId = habit.id,
                            date = today,
                            completed = true
                        )
                    )
                }

                loadHabits()

            } catch (e: Exception) {
                showMessage("Gagal menyimpan: ${e.message}")
            }
        }
    }

    private fun showHabitDialog(habit: Habit? = null) {

        val input = EditText(this).apply {
            hint = "Nama kebiasaan"
            setSingleLine(true)
            setText(habit?.name ?: "")
        }

        AlertDialog.Builder(this)
            .setTitle(
                if (habit == null) "Tambah Habit"
                else "Edit Habit"
            )
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->

                val name = input.text.toString().trim()

                if (name.isEmpty()) {
                    showMessage("Nama habit tidak boleh kosong")
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    try {
                        if (habit == null) {
                            database.habitDao().insertHabit(
                                Habit(name = name)
                            )
                        } else {
                            database.habitDao().updateHabit(
                                habit.copy(name = name)
                            )
                        }

                        loadHabits()

                    } catch (e: Exception) {
                        showMessage("Gagal menyimpan habit")
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showHabitMenu(habit: Habit) {

        val options = arrayOf(
            "Edit nama",
            "Hapus habit"
        )

        AlertDialog.Builder(this)
            .setTitle(habit.name)
            .setItems(options) { _, which ->

                when (which) {
                    0 -> showHabitDialog(habit)
                    1 -> confirmDelete(habit)
                }
            }
            .show()
    }

    private fun confirmDelete(habit: Habit) {

        AlertDialog.Builder(this)
            .setTitle("Hapus Habit?")
            .setMessage(
                "Habit ini akan diarsipkan. " +
                "Riwayat sebelumnya tetap disimpan."
            )
            .setPositiveButton("Hapus") { _, _ ->

                lifecycleScope.launch {
                    try {
                        database.habitDao().updateHabit(
                            habit.copy(isActive = false)
                        )

                        loadHabits()

                    } catch (e: Exception) {
                        showMessage("Gagal menghapus habit")
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmReset() {

        AlertDialog.Builder(this)
            .setTitle("Reset Hari Ini?")
            .setMessage(
                "Semua centang hari ini akan dibatalkan. " +
                "Riwayat tanggal lain tidak berubah."
            )
            .setPositiveButton("Reset") { _, _ ->

                lifecycleScope.launch {
                    try {
                        val habits =
                            database.habitDao().getActiveHabits()

                        habits.forEach { habit ->
                            database.habitDao().deleteCompletion(
                                habit.id,
                                today
                            )
                        }

                        loadHabits()

                    } catch (e: Exception) {
                        showMessage("Gagal mereset habit")
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
