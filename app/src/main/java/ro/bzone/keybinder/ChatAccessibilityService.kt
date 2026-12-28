
package ro.bzone.keybinder

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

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

        // Atinge zona de chat.
        val path = Path().apply {
            moveTo(width * 0.30f, height * 0.25f)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    path, 0, 100
                )
            )
            .build()

        dispatchGesture(
            gesture,
            object : GestureResultCallback() {

                override fun onCompleted(
                    gestureDescription: GestureDescription?
                ) {
                    handler.postDelayed({
                        writeAndSend(command)
                    }, 1000)
                }

                override fun onCancelled(
                    gestureDescription: GestureDescription?
                ) {}
            },
            null
        )
    }

    private fun writeAndSend(command: String) {
        val root = rootInActiveWindow ?: return
        val editText = findEditable(root) ?: return

        editText.performAction(
            AccessibilityNodeInfo.ACTION_FOCUS
        )

        val arguments = Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                command
            )
        }

        val inserted = editText.performAction(
            AccessibilityNodeInfo.ACTION_SET_TEXT,
            arguments
        )

        if (!inserted) return

        handler.postDelayed({
            val currentRoot = rootInActiveWindow
                ?: return@postDelayed

            val sendButton = findSendButton(currentRoot)

            if (sendButton != null) {
                sendButton.performAction(
                    AccessibilityNodeInfo.ACTION_CLICK
                )
            }
        }, 500)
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

    private fun findSendButton(
        node: AccessibilityNodeInfo
    ): AccessibilityNodeInfo? {

        val description = node.contentDescription
            ?.toString()?.lowercase() ?: ""

        val text = node.text
            ?.toString()?.lowercase() ?: ""

        if (node.isClickable &&
            (description.contains("enter") ||
             description.contains("send") ||
             text == "send" ||
             text == "trimite")
        ) {
            return node
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findSendButton(child)

            if (result != null) return result
        }

        return null
    }

    override fun onDestroy() {
        instance = null
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
