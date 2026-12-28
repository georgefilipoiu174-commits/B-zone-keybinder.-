
package samp.keybinder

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
                Toast.makeText(this, "Meniul a pornit", Toast.LENGTH_SHORT).show()
            }
        }

        addButton("Fereastră flotantă") {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            } else {
                startService(Intent(this, OverlayService::class.java))
            }
        }

        addButton("Binduri") {
            Toast.makeText(this, "Editorul de binduri urmează să fie adăugat", Toast.LENGTH_SHORT).show()
        }

        addButton("Setări") {
            Toast.makeText(this, "Setările urmează să fie adăugate", Toast.LENGTH_SHORT).show()
        }

        setContentView(layout)
    }

    private fun addButton(title: String, action: () -> Unit) {
        layout.addView(Button(this).apply {
            text = title
            setOnClickListener { action() }
        })
    }
}
