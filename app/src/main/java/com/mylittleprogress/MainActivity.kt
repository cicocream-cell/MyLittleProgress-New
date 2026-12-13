
package com.mylittleprogress

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            setBackgroundColor(Color.rgb(248, 248, 244))
        }

        val title = TextView(this).apply {
            text = "My Little Progress"
            textSize = 26f
            setTextColor(Color.rgb(45, 65, 55))
            gravity = Gravity.CENTER
        }

        layout.addView(title)

        val subtitle = TextView(this).apply {
            text = "\nSmall steps, meaningful progress.\n"
            textSize = 15f
            gravity = Gravity.CENTER
        }

        layout.addView(subtitle)

        habits.forEach { habit ->
            val item = TextView(this).apply {
                text = "□  $habit"
                textSize = 18f
                setTextColor(Color.DKGRAY)
                setPadding(16, 24, 16, 24)
                setBackgroundColor(Color.WHITE)
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 8, 0, 8)
            layout.addView(item, params)
        }

        setContentView(layout)
    }
}
