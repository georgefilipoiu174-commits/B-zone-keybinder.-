
package ro.bzone.keybinder

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class ChatAccessibilityService : AccessibilityService() {

    companion object {
        var instance: ChatAccessibilityService? = null

        fun sendCommand(command: String) {
            instance?.executeCommand(command)
        }
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    fun executeCommand(command: String) {
        if (command.isBlank()) return

        val width = resources.displayMetrics.widthPixels.toFloat()
        val height = resources.displayMetrics.heightPixels.toFloat()

        val path = Path().apply {
            moveTo(width * 0.30f, height * 0.25f)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(path, 0, 100)
            )
            .build()

        dispatchGesture(gesture, object : GestureResultCallback() {

            override fun onCompleted(
                gestureDescription: GestureDescription?
            ) {
                handler.postDelayed({
                    writeCommand(command)
                }, 1000)
            }

            override fun onCancelled(
                gestureDescription: GestureDescription?
            ) {
                showMessage("Atingerea a fost anulată")
            }

        }, null)
    }

    private fun writeCommand(command: String) {
        val root = rootInActiveWindow

        if (root == null) {
            showMessage("Nu pot accesa fereastra jocului")
            return
        }

        val editText = findEditable(root)

        if (editText == null) {
            showMessage("Chatul nu este detectat")
            return
        }

        editText.performAction(
            AccessibilityNodeInfo.ACTION_FOCUS
        )

        val arguments = Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                command
            )
        }

        val success = editText.performAction(
            AccessibilityNodeInfo.ACTION_SET_TEXT,
            arguments
        )

        if (success) {
            showMessage("Comanda $command a fost introdusă")
        } else {
            showMessage("Câmp găsit, dar scrierea a eșuat")
        }
    }

    private fun findEditable(
        node: AccessibilityNodeInfo
    ): AccessibilityNodeInfo? {

        if (node.isEditable) return node

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findEditable(child)

            if (result != null) return result
        }

        return null
    }

    private fun showMessage(message: String) {
        handler.post {
            Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroy() {
        instance = null
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
