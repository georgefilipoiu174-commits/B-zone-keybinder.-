package ro.bzone.keybinder

import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: Button? = null
    private var panel: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (bubble == null) showBubble()
        return START_STICKY
    }

    private fun params(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.END
        x = 20
        y = 180
    }

    private fun showBubble() {
        val b = Button(this).apply {
            text = "BZ"
            setOnClickListener {
                if (panel == null) showPanel() else hidePanel()
            }
        }
        bubble = b
        wm.addView(b, params(110, 110))
    }

    private fun showPanel() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(32, 38, 48))
        }

        box.addView(TextView(this).apply {
            text = "B-ZONE KEYBINDER"
            setTextColor(Color.WHITE)
            textSize = 18f
        })

        val prefs = getSharedPreferences("commands", Context.MODE_PRIVATE)
        val defaults = listOf(
            "/stats", "/inventory", "/gps", "/help",
            "/admins", "/report", "/id", "/pay"
        )
        val saved = prefs.getString("list", null)
        val commands = saved?.split("\n")
            ?.filter { it.isNotBlank() } ?: defaults

        commands.forEach { command ->
            box.addView(Button(this).apply {
                text = command
                setOnClickListener { copyCommand(command) }
            })
        }

        val input = EditText(this).apply {
            hint = "Comandă nouă, ex. /stats"
            setSingleLine(true)
        }
        box.addView(input)

        box.addView(Button(this).apply {
            text = "+ Adaugă comandă"
            setOnClickListener {
                val value = input.text.toString().trim()
                if (value.isNotEmpty()) {
                    val updated = (commands + value).distinct()
                    prefs.edit()
                        .putString("list", updated.joinToString("\n"))
                        .apply()
                    hidePanel()
                    showPanel()
                }
            }
        })

        box.addView(Button(this).apply {
            text = "Închide meniul"
            setOnClickListener { hidePanel() }
        })

        panel = box
        val p = params(
            (resources.displayMetrics.widthPixels * 0.72).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        ).apply {
            flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            x = 12
            y = 300
        }
        wm.addView(box, p)
    }

    private fun copyCommand(command: String) {
        val clipboard =
            getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(
            ClipData.newPlainText("SA-MP command", command)
        )
        Toast.makeText(
            this,
            "$command copiat. Deschide chatul și lipește comanda.",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun hidePanel() {
        panel?.let { wm.removeView(it) }
        panel = null
    }

    override fun onDestroy() {
        hidePanel()
        bubble?.let { wm.removeView(it) }
        bubble = null
        super.onDestroy()
    }
}
