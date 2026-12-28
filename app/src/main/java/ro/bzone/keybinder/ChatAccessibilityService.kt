
package ro.bzone.keybinder

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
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

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Ascultă evenimentele jocului.
    }

    override fun onInterrupt() {}

    fun executeCommand(command: String) {
        val root = rootInActiveWindow ?: return

        val editText = findEditable(root) ?: return

        editText.performAction(
            AccessibilityNodeInfo.ACTION_FOCUS
        )

        editText.performAction(
            AccessibilityNodeInfo.ACTION_SET_TEXT,
            android.os.Bundle().apply {
                putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                    command
                )
            }
        )

        Handler(Looper.getMainLooper()).postDelayed({
            val currentRoot = rootInActiveWindow ?: return@postDelayed

            val sendButton = findSendButton(currentRoot)

            sendButton?.performAction(
                AccessibilityNodeInfo.ACTION_CLICK
            )
        }, 300)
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

        val text = node.text?.toString()?.lowercase() ?: ""

        if (node.isClickable &&
            (text == "send" || text == "trimite")) {
            return node
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findSendButton(child)
            if (result != null) return result
        }

        return null
    }

    fun tap(x: Float, y: Float) {
        val path = Path().apply {
            moveTo(x, y)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    path,
                    0,
                    100
                )
            )
            .build()

        dispatchGesture(gesture, null, null)
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }
}
