package com.pinncoder.aioperator

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log

class OperatorAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile var instance: OperatorAccessibilityService? = null
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.i("AI_OPERATOR_UI", "Accessibility connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        val labels = mutableListOf<String>()
        collectLabels(root, labels, 0)
        Log.d("AI_OPERATOR_UI", "Visible labels: ${labels.take(60).joinToString(" | ")}")
        root.recycle()
    }

    private fun collectLabels(node: AccessibilityNodeInfo, output: MutableList<String>, depth: Int) {
        if (depth > 14 || output.size >= 100) return
        val text = node.text?.toString()?.trim().orEmpty()
        val description = node.contentDescription?.toString()?.trim().orEmpty()
        if (text.isNotBlank()) output.add(text) else if (description.isNotBlank()) output.add(description)
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            collectLabels(child, output, depth + 1)
            child.recycle()
        }
    }

    fun clickVisibleText(query: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val matches = root.findAccessibilityNodeInfosByText(query)
        val clicked = matches.firstOrNull()?.let { node ->
            var current: AccessibilityNodeInfo? = node
            var depth = 0
            var success = false
            while (current != null && depth < 8 && !success) {
                success = current.isClickable && current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                current = if (!success) current.parent else null
                depth++
            }
            node.recycle()
            success
        } ?: false
        matches.drop(1).forEach { it.recycle() }
        root.recycle()
        return clicked
    }

    fun scrollForward(): Boolean {
        val root = rootInActiveWindow ?: return false
        val scrolled = scrollFirstScrollable(root, 0)
        root.recycle()
        return scrolled
    }

    private fun scrollFirstScrollable(node: AccessibilityNodeInfo, depth: Int): Boolean {
        if (depth > 14) return false
        if (node.isScrollable && node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) return true
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            val success = scrollFirstScrollable(child, depth + 1)
            child.recycle()
            if (success) return true
        }
        return false
    }

    fun goBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)
    fun goHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)
    fun openNotifications(): Boolean = performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)

    override fun onInterrupt() { Log.w("AI_OPERATOR_UI", "Accessibility interrupted") }
    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }
}
