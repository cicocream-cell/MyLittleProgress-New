
package com.mylittleprogress

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val habits = arrayOf(
        "Bangun pagi",
        "Membaca buku",
        "Olahraga",
        "Minum air putih",
        "Belajar",
        "Tidur tepat waktu"
    )

    private val completed = BooleanArray(6)
    private lateinit var progressText: TextView
    private lateinit var progressBar: TextView
    private lateinit var habitContainer: LinearLayout

    private val prefs by lazy {
        getSharedPreferences("habit_data", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        for (i in habits.indices) {
            completed[i] = prefs.getBoolean("habit_$i", false)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 24)
            setBackgroundColor(Color.rgb(248, 248, 244))
        }

        val title = TextView(this).apply {
            text = "My Little Progress"
            textSize = 27f
            setTextColor(Color.rgb(45, 65, 55))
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
            textSize = 18f
            setTextColor(Color.rgb(45, 65, 55))
            gravity = Gravity.CENTER
        }

        root.addView(progressText)

        progressBar = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 20)
            setTextColor(Color.rgb(75, 120, 90))
        }

        root.addView(progressBar)

        val heading = TextView(this).apply {
            text = "Daily Habits"
            textSize = 20f
            setTextColor(Color.rgb(45, 65, 55))
            setPadding(0, 8, 0, 12)
        }

        root.addView(heading)

        habitContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scrollView = ScrollView(this)
        scrollView.addView(habitContainer)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val resetButton = Button(this).apply {
            text = "Reset Hari Ini"
            setOnClickListener {
                for (i in completed.indices) {
                    completed[i] = false
                    prefs.edit().putBoolean("habit_$i", false).apply()
                }
                updateUI()
            }
        }

        root.addView(resetButton)

        setContentView(root)

        updateUI()
    }

    private fun updateUI() {
        val total = completed.count { it }
        val percentage = (total * 100) / habits.size

        progressText.text = "Progress Hari Ini: $percentage%"
        progressBar.text = "${"■".repeat(total)}${"□".repeat(habits.size - total)}"

        habitContainer.removeAllViews()

        habits.forEachIndexed { index, habit ->

            val item = Button(this).apply {
                text = if (completed[index]) {
                    "✓  $habit"
                } else {
                    "□  $habit"
                }

                textSize = 16f
                isAllCaps = false

                setTextColor(
                    if (completed[index]) Color.WHITE
                    else Color.rgb(45, 65, 55)
                )

                setBackgroundColor(
                    if (completed[index]) Color.rgb(91, 133, 103)
                    else Color.WHITE
                )

                setOnClickListener {
                    completed[index] = !completed[index]

                    prefs.edit()
                        .putBoolean("habit_$index", completed[index])
                        .apply()

                    updateUI()
                }
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 6, 0, 6)

            habitContainer.addView(item, params)
        }
    }
}
