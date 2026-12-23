package com.pinncoder.aioperator

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log

class OperatorAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        val visibleLabels = mutableListOf<String>()
        collectLabels(root, visibleLabels, depth = 0)
        Log.d("AI_OPERATOR_UI", "Visible UI labels: ${visibleLabels.take(80)}")
        root.recycle()
    }

    private fun collectLabels(node: AccessibilityNodeInfo, output: MutableList<String>, depth: Int) {
        if (depth > 18 || output.size >= 100) return
        val label = node.text?.toString()?.takeIf { it.isNotBlank() }
            ?: node.contentDescription?.toString()?.takeIf { it.isNotBlank() }
        if (label != null) output.add(label)
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectLabels(child, output, depth + 1)
            child.recycle()
        }
    }

    override fun onInterrupt() {
        Log.d("AI_OPERATOR_UI", "Accessibility service interrupted")
    }
}
