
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
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class OverlayService : Service() {

    private lateinit var wm: WindowManager

    private var bubble: Button? = null
    private var panel: LinearLayout? = null
    private var closeButton: Button? = null

    private var panelParams: WindowManager.LayoutParams? = null
    private var closeParams: WindowManager.LayoutParams? = null

    private var panelWidth = 850
    private var panelHeight = 1100

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        if (bubble == null) showBubble()

        return START_STICKY
    }

    private fun params(w: Int, h: Int): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            w,
            h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20)
            y = dp(180)
        }
    }

    // MUTARE FEREASTRA
    private fun makeDraggable(
        view: View,
        layoutParams: WindowManager.LayoutParams,
        onClick: (() -> Unit)? = null
    ) {

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        view.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    startX = layoutParams.x
                    startY = layoutParams.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {

                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()

                    if (abs(dx) > 5 || abs(dy) > 5) {
                        moved = true
                    }

                    if (moved) {
                        layoutParams.x = startX + dx
                        layoutParams.y = startY + dy

                        try {
                            wm.updateViewLayout(view, layoutParams)
                        } catch (_: Exception) {
                        }
                    }

                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) onClick?.invoke()
                    true
                }

                else -> true
            }
        }
    }

    // BULA SAMP
    private fun showBubble() {

        val b = Button(this).apply {
            text = "SAMP"
            textSize = 17f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(20, 120, 220))
        }

        val p = params(dp(65), dp(65))

        bubble = b

        wm.addView(b, p)

        makeDraggable(b, p) {
            if (panel == null) {
                showPanel()
            } else {
                hidePanel()
            }
        }
    }

    // MENIU PRINCIPAL
    private fun showPanel() {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.rgb(32, 38, 48))
        }

        // BARA DE TITLU - POATE FI MUTATA
        val title = TextView(this).apply {
            text = "SAMP KeyBinder"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(12), dp(8), dp(12))
            setBackgroundColor(Color.rgb(20, 90, 160))
        }

        box.addView(
            title,
            LinearLayout.LayoutParams(
                -1,
                dp(55)
            )
        )

        // REDIMENSIONARE
        val resizeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val smaller = Button(this).apply {
            text = "− Micșorează"
        }

        val bigger = Button(this).apply {
            text = "+ Mărește"
        }

        resizeRow.addView(
            smaller,
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )

        resizeRow.addView(
            bigger,
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )

        box.addView(resizeRow)

        // LISTA DE COMENZI
        val prefs = getSharedPreferences(
            "commands",
            Context.MODE_PRIVATE
        )

        val defaults = listOf(
            "/stats",
            "/inventory",
            "/gps",
            "/help",
            "/admins",
            "/report",
            "/id",
            "/pay"
        )

        val saved = prefs.getString("list", null)

        val commands = saved?.split("\n")
            ?.filter { it.isNotBlank() }
            ?: defaults

        val commandList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        commands.forEach { command ->

            val commandButton = Button(this).apply {
                text = command
                textSize = 15f

                setOnClickListener {
                    copyCommand(command)
                }
            }

            commandList.addView(
                commandButton,
                LinearLayout.LayoutParams(
                    -1,
                    dp(48)
                )
            )
        }

        val scroll = ScrollView(this).apply {
            addView(commandList)
        }

        box.addView(
            scroll,
            LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        )

        // ADAUGARE COMANDA
        val input = EditText(this).apply {
            hint = "Comandă nouă, ex. /stats"
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }

        box.addView(input)

        val addButton = Button(this).apply {
            text = "+ Adaugă comandă"

            setOnClickListener {

                val value = input.text.toString().trim()

                if (value.isNotEmpty()) {

                    val updated = (commands + value).distinct()

                    prefs.edit()
                        .putString(
                            "list",
                            updated.joinToString("\n")
                        )
                        .apply()

                    hidePanel()
                    showPanel()

                } else {
                    Toast.makeText(
                        this@OverlayService,
                        "Introdu o comandă!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        box.addView(addButton)

        // FEREASTRA
        panelWidth = panelWidth.coerceIn(
            dp(240),
            resources.displayMetrics.widthPixels
        )

        panelHeight = panelHeight.coerceIn(
            dp(300),
            resources.displayMetrics.heightPixels
        )

        val p = params(panelWidth, panelHeight).apply {
            flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        }

        panel = box
        panelParams = p

        wm.addView(box, p)

        // MUTARE MENIU PRIN TITLU
        makeDraggable(title, p)

        // BUTOANE REDIMENSIONARE
        smaller.setOnClickListener {
            resizePanel(-dp(40), -dp(60))
        }

        bigger.setOnClickListener {
            resizePanel(dp(40), dp(60))
        }

        // BUTON SEPARAT DE ÎNCHIDERE
        showCloseButton()
    }

    // REDIMENSIONARE MENIU
    private fun resizePanel(dw: Int, dh: Int) {

        val box = panel ?: return
        val p = panelParams ?: return

        val maxWidth = resources.displayMetrics.widthPixels
        val maxHeight = resources.displayMetrics.heightPixels

        panelWidth = (panelWidth + dw).coerceIn(
            dp(240),
            maxWidth
        )

        panelHeight = (panelHeight + dh).coerceIn(
            dp(300),
            maxHeight
        )

        p.width = panelWidth
        p.height = panelHeight

        try {
            wm.updateViewLayout(box, p)
        } catch (_: Exception) {
        }
    }

    // BUTON DE ÎNCHIDERE MUTABIL
    private fun showCloseButton() {

        val close = Button(this).apply {
            text = "X"
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(190, 35, 35))
        }

        val p = params(dp(48), dp(48)).apply {
            x = dp(250)
            y = dp(180)
        }

        closeButton = close
        closeParams = p

        wm.addView(close, p)

        makeDraggable(close, p) {
            hidePanel()
        }
    }

    // COPIERE COMANDA
    private fun copyCommand(command: String) {

        val clipboard = getSystemService(
            CLIPBOARD_SERVICE
        ) as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText(
                "SA-MP command",
                command
            )
        )

        Toast.makeText(
            this,
            "$command copiată. Deschide chatul și lipește comanda.",
            Toast.LENGTH_LONG
        ).show()
    }

    // ÎNCHIDERE MENIU
    private fun hidePanel() {

        panel?.let {
            try {
                wm.removeView(it)
            } catch (_: Exception) {
            }
        }

        closeButton?.let {
            try {
                wm.removeView(it)
            } catch (_: Exception) {
            }
        }

        panel = null
        closeButton = null
        panelParams = null
        closeParams = null
    }

    override fun onDestroy() {

        hidePanel()

        bubble?.let {
            try {
                wm.removeView(it)
            } catch (_: Exception) {
            }
        }

        bubble = null

        super.onDestroy()
    }
}
