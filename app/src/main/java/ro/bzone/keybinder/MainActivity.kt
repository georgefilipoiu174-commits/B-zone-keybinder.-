
package ro.bzone.keybinder

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var layout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 40, 30, 30)
        }

        layout.addView(TextView(this).apply {
            text = "SAMP KEYBINDER"
            textSize = 26f
            setPadding(0, 0, 0, 25)
        })

        addButton("Pornește meniul") {
            startOverlay()
        }

        addButton("Fereastră flotantă") {
            startOverlay()
        }

        addButton("Binduri") {
            startActivity(
                Intent(this, BindActivity::class.java)
            )
        }

        addButton("Setări") {
            Toast.makeText(
                this,
                "Setările vor fi adăugate în continuare",
                Toast.LENGTH_SHORT
            ).show()
        }

        setContentView(layout)
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            startService(
                Intent(this, OverlayService::class.java)
            )
            Toast.makeText(
                this,
                "Fereastra flotantă a pornit",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun addButton(title: String, action: () -> Unit) {
        layout.addView(Button(this).apply {
            text = title
            setOnClickListener { action() }
        })
    }
}
