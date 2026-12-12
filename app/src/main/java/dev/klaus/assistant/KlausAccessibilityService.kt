package dev.klaus.assistant

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class KlausAccessibilityService : AccessibilityService() {
    companion object { var active: KlausAccessibilityService? = null; private set }
    override fun onServiceConnected() { super.onServiceConnected(); active = this }
    override fun onUnbind(intent: android.content.Intent?): Boolean { active = null; return super.onUnbind(intent) }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun tapText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        try {
            val matches = root.findAccessibilityNodeInfosByText(text)
            for (match in matches) {
                var node: AccessibilityNodeInfo? = match
                while (node != null) {
                    if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
                    node = node.parent
                }
            }
            return false
        } finally { root.recycle() }
    }

    fun typeText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        try {
            val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
            if (!focused.isEditable) return false
            val args = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) }
            return focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        } finally { root.recycle() }
    }

    fun scrollDown(): Boolean {
        val root = rootInActiveWindow ?: return false
        try { return scrollNode(root) } finally { root.recycle() }
    }

    private fun scrollNode(node: AccessibilityNodeInfo): Boolean {
        if (node.isScrollable && node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) return true
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (scrollNode(child)) return true
        }
        return false
    }
}
