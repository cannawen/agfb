package com.example.agfb.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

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
    private val handler = Handler(Looper.getMainLooper())
    private var timeoutRunnable: Runnable? = null


    companion object {
        const val CHECK_IN_BUTTON_TEXT = "Reserve shifts"
        const val ENTER_CODE_MANUALLY_BUTTON_TEXT = "Enter code manually"
        const val CODE_TEXT_FIELD_ID = "com.vome.vomevolunteer:id/etCode"
        const val FINAL_ENTER_BUTTON_TEXT = "Enter"
        const val CODE_TO_ENTER = "32284643"
        const val TIMEOUT_MS = 10000L // 10 seconds
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && event.packageName == "com.vome.vomevolunteer") {
            if (currentState == State.IDLE) {
                setCurrentState(State.VOME_OPENED)
            }
        }

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            if (event.packageName == "com.vome.vomevolunteer") {
                val rootNode = rootInActiveWindow ?: return

                when (currentState) {
                    State.VOME_OPENED -> {
                        if (!findAndPerformAction(rootNode, CHECK_IN_BUTTON_TEXT, AccessibilityNodeInfo.ACTION_CLICK)) {
                            // Error is handled in findAndPerformAction
                        } else {
                            setCurrentState(State.CHECK_IN_CLICKED)
                        }
                    }
                    State.CHECK_IN_CLICKED -> {
                        if (!findAndPerformAction(rootNode, ENTER_CODE_MANUALLY_BUTTON_TEXT, AccessibilityNodeInfo.ACTION_CLICK)) {
                            // Error is handled in findAndPerformAction
                        } else {
                            setCurrentState(State.ENTER_CODE_MANUALLY_CLICKED)
                        }
                    }
                    State.ENTER_CODE_MANUALLY_CLICKED -> {
                        val textField = findNodesByViewId(rootNode, CODE_TEXT_FIELD_ID).firstOrNull()
                        if (textField != null) {
                            val arguments = Bundle()
                            arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, CODE_TO_ENTER)
                            if (textField.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) {
                                setCurrentState(State.CODE_ENTERED)
                            } else {
                                showToast("Failed to enter code")
                                setCurrentState(State.IDLE)
                            }
                        }
                    }
                    State.CODE_ENTERED -> {
                        if (!findAndPerformAction(rootNode, FINAL_ENTER_BUTTON_TEXT, AccessibilityNodeInfo.ACTION_CLICK)) {
                           // Error is handled in findAndPerformAction
                        } else {
                            setCurrentState(State.FINAL_ENTER_CLICKED)
                        }
                    }
                    State.FINAL_ENTER_CLICKED -> {
                        showToast("Automation completed successfully")
                        setCurrentState(State.IDLE)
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
        showToast("Could not find button with text: $text")
        setCurrentState(State.IDLE)
        return false
    }

    private fun findNodesByViewId(rootNode: AccessibilityNodeInfo, viewId: String): List<AccessibilityNodeInfo> {
        val nodes = rootNode.findAccessibilityNodeInfosByViewId(viewId)
        if(nodes.isEmpty()){
            showToast("Could not find text field")
            setCurrentState(State.IDLE)
        }
        return nodes
    }

    private fun setCurrentState(newState: State) {
        if (currentState != newState) {
            currentState = newState
            Log.d("VomeAccessibilityService", "State changed to: $newState")

            // Cancel previous timeout
            timeoutRunnable?.let { handler.removeCallbacks(it) }

            // Set a new timeout for the new state
            if (newState != State.IDLE && newState != State.FINAL_ENTER_CLICKED) {
                timeoutRunnable = Runnable {
                    if (currentState == newState) {
                        showToast("Automation timed out")
                        setCurrentState(State.IDLE)
                    }
                }
                handler.postDelayed(timeoutRunnable!!, TIMEOUT_MS)
            }
        }
    }


    private fun showToast(message: String) {
        handler.post {
            Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onInterrupt() {
        Log.d("VomeAccessibilityService", "onInterrupt")
        setCurrentState(State.IDLE)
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
