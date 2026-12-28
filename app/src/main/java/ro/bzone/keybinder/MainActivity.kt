
package ro.bzone.keybinder

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 40, 30, 30)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "SAMP KEYBINDER"
            textSize = 26f
            setTextColor(Color.BLACK)
        }

        layout.addView(title)

        layout.addView(Button(this).apply {
            text = "Aplicația funcționează!"
        })

        setContentView(layout)
    }
}
