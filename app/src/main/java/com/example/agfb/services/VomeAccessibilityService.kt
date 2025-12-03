package com.example.agfb.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Bundle
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class VomeAccessibilityService : AccessibilityService() {

    private enum class State {
        IDLE,
        VOME_OPENED,
        CHECK_IN_CLICKED,
        ENTER_CODE_MANUALLY_CLICKED,
        CODE_ENTERED,
        FINAL_ENTER_CLICKED
    }

    private var currentState = State.IDLE

    companion object {
        const val CHECK_IN_BUTTON_TEXT = "Check-in"
        const val ENTER_CODE_MANUALLY_BUTTON_TEXT = "Enter code manually"
        const val CODE_TEXT_FIELD_ID = "com.vome.vomevolunteer:id/etCode"
        const val FINAL_ENTER_BUTTON_TEXT = "Enter"
        const val CODE_TO_ENTER = "32284643"
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && event.packageName == "com.vome.vomevolunteer") {
            if (currentState == State.IDLE) {
                currentState = State.VOME_OPENED
            }
        }

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            if (event.packageName == "com.vome.vomevolunteer") {
                val rootNode = rootInActiveWindow ?: return

                when (currentState) {
                    State.VOME_OPENED -> {
                        if (findAndPerformAction(rootNode, CHECK_IN_BUTTON_TEXT, AccessibilityNodeInfo.ACTION_CLICK)) {
                            currentState = State.CHECK_IN_CLICKED
                        }
                    }
                    State.CHECK_IN_CLICKED -> {
                        if (findAndPerformAction(rootNode, ENTER_CODE_MANUALLY_BUTTON_TEXT, AccessibilityNodeInfo.ACTION_CLICK)) {
                            currentState = State.ENTER_CODE_MANUALLY_CLICKED
                        }
                    }
                    State.ENTER_CODE_MANUALLY_CLICKED -> {
                        val textField = findNodesByViewId(rootNode, CODE_TEXT_FIELD_ID).firstOrNull()
                        if (textField != null) {
                            val arguments = Bundle()
                            arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, CODE_TO_ENTER)
                            if (textField.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) {
                                currentState = State.CODE_ENTERED
                            }
                        }
                    }
                    State.CODE_ENTERED -> {
                        if (findAndPerformAction(rootNode, FINAL_ENTER_BUTTON_TEXT, AccessibilityNodeInfo.ACTION_CLICK)) {
                            currentState = State.FINAL_ENTER_CLICKED
                        }
                    }
                    State.FINAL_ENTER_CLICKED -> {
                        // All steps are done, reset state
                        currentState = State.IDLE
                    }
                    State.IDLE -> {
                        // Do nothing
                    }
                }
            }
        }
    }

    private fun findAndPerformAction(rootNode: AccessibilityNodeInfo, text: String, action: Int): Boolean {
        val nodes = rootNode.findAccessibilityNodeInfosByText(text)
        for (node in nodes) {
            if (node.isClickable) {
                Log.d("VomeAccessibilityService", "Performing action $action on node: ${node.text}")
                node.performAction(action)
                return true
            }
        }
        return false
    }

    private fun findNodesByViewId(rootNode: AccessibilityNodeInfo, viewId: String): List<AccessibilityNodeInfo> {
        return rootNode.findAccessibilityNodeInfosByViewId(viewId)
    }

    override fun onInterrupt() {
        Log.d("VomeAccessibilityService", "onInterrupt")
        currentState = State.IDLE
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
