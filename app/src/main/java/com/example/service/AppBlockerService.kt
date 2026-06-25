package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.util.Log
import android.os.Handler
import android.os.Looper

class AppBlockerService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            checkAndBlock(packageName)
        }
    }

    private fun checkAndBlock(packageName: String) {
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val remainingTime = prefs.getInt("remaining_time", 120)
        val isLockEnabled = prefs.getBoolean("lock_enabled", false)
        
        val allowedPackages = listOf(
            "com.aistudio.learntounlock.lkjq",
            "com.android.systemui",
            "com.android.settings",
            "com.google.android.inputmethod.latin",
            "com.android.launcher",
            "com.android.launcher3",
            "com.google.android.apps.nexuslauncher",
            "com.sec.android.app.launcher"
        )
        
        if (isLockEnabled && remainingTime <= 0 && !allowedPackages.contains(packageName)) {
            Log.d("AppBlocker", "Blocking app: $packageName")
            performGlobalAction(GLOBAL_ACTION_HOME)
            
            val intent = packageManager.getLaunchIntentForPackage("com.aistudio.learntounlock.lkjq")
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
            }
        }
    }

    override fun onInterrupt() {}
}
