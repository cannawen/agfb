package com.example.agfb.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class VomeAccessibilityService : AccessibilityService() {

    companion object {
        // TODO: Replace these with the actual text of the buttons you want to click
        val BUTTON_TEXTS_TO_CLICK = listOf("VOLUNTEER", "Log In", "Email", "Password", "LOG IN")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || event?.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            if (event.packageName == "com.vome.vomevolunteer") {
                val rootNode = rootInActiveWindow
                if (rootNode != null) {
                    for (buttonText in BUTTON_TEXTS_TO_CLICK) {
                        val nodes = findNodesByText(rootNode, buttonText)
                        for (node in nodes) {
                            performClick(node)
                            // Optional: add a delay between clicks if needed
                            // Thread.sleep(1000)
                        }
                    }
                }
            }
        }
    }

    private fun findNodesByText(rootNode: AccessibilityNodeInfo, text: String): List<AccessibilityNodeInfo> {
        return rootNode.findAccessibilityNodeInfosByText(text)
    }

    private fun performClick(node: AccessibilityNodeInfo) {
        if (node.isClickable) {
            Log.d("VomeAccessibilityService", "Clicking on node: ${node.text}")
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
    }


    override fun onInterrupt() {
        Log.d("VomeAccessibilityService", "onInterrupt")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("VomeAccessibilityService", "Service connected")
        val info = AccessibilityServiceInfo()
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        info.packageNames = arrayOf("com.vome.vomevolunteer")
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
        serviceInfo = info
    }
}
