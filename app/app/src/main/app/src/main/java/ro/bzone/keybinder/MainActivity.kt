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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 40, 30, 30)
        }

        layout.addView(TextView(this).apply {
            text = "B-ZONE KEYBINDER"
            textSize = 24f
        })

        layout.addView(Button(this).apply {
            text = "Permite afișarea peste alte aplicații"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        })

        layout.addView(Button(this).apply {
            text = "Pornește KeyBinder"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                    finish()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Activează permisiunea mai întâi",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })

        setContentView(layout)
    }
}
