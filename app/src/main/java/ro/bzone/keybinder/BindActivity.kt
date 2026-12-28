
package ro.bzone.keybinder

import android.app.Activity
import android.os.Bundle
import android.widget.*
import android.content.Context

class BindActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("samp_binds", Context.MODE_PRIVATE)
    }

    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 30, 30, 30)
        }

        root.addView(TextView(this).apply {
            text = "SAMP KEYBINDER - BINDURI"
            textSize = 22f
        })

        val key = EditText(this).apply {
            hint = "Tasta (ex: F1)"
        }

        val command = EditText(this).apply {
            hint = "Comanda (ex: /help)"
        }

        root.addView(key)
        root.addView(command)

        root.addView(Button(this).apply {
            text = "Adaugă bind"
            setOnClickListener {
                val k = key.text.toString().trim()
                val c = command.text.toString().trim()

                if (k.isNotEmpty() && c.isNotEmpty()) {
                    val old = prefs.getString(k, null)
                    prefs.edit().putString(k, c).apply()
                    key.text.clear()
                    command.text.clear()
                    refreshList()
                    Toast.makeText(
                        this@BindActivity,
                        if (old == null) "Bind adăugat" else "Bind modificat",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@BindActivity,
                        "Completează tasta și comanda",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })

        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(list)

        setContentView(root)
        refreshList()
    }

    private fun refreshList() {
        list.removeAllViews()

        prefs.all.toSortedMap().forEach { (k, value) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            row.addView(TextView(this).apply {
                text = "$k  →  $value"
                textSize = 16f
            }, LinearLayout.LayoutParams(0, -2, 1f))

            row.addView(Button(this).apply {
                text = "Șterge"
                setOnClickListener {
                    prefs.edit().remove(k).apply()
                    refreshList()
                }
            })

            list.addView(row)
        }
    }
}
