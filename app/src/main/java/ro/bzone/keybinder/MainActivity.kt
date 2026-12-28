package ro.bzone.keybinder

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(30, 40, 30, 30)
            setBackgroundColor(Color.rgb(20, 25, 35))
        }

        val title = TextView(this).apply {
            text = "SAMP KEYBINDER"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "KeyBinder pentru B-Zone"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        layout.addView(subtitle)

        fun addButton(label: String, action: () -> Unit) {
            val button = Button(this).apply {
                text = label
                textSize = 16f
                isAllCaps = false
                setOnClickListener { action() }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 15, 0, 0)
            layout.addView(button, params)
        }

        addButton("PORNEȘTE KEYBINDER") {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                startService(Intent(this, OverlayService::class.java))
                Toast.makeText(this, "KeyBinder pornit!", Toast.LENGTH_SHORT).show()
            }
        }

        addButton("CONFIGURARE COMENZI") {
            startActivity(Intent(this, BindActivity::class.java))
        }

        addButton("ACCESIBILITATE") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        addButton("OPREȘTE KEYBINDER") {
            stopService(Intent(this, OverlayService::class.java))
            Toast.makeText(this, "KeyBinder oprit!", Toast.LENGTH_SHORT).show()
        }

        setContentView(layout)
    }
}
