package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.util.Log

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
            
            if (!LockStateManager.isLocked.value) {
                LockStateManager.setLocked(true)
                val intentService = Intent(this, LockOverlayService::class.java)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    startForegroundService(intentService)
                } else {
                    startService(intentService)
                }
                
                // Launch LockActivity for optional App Pinning support
                val intentActivity = Intent(this, LockActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(intentActivity)
            } else {
                // Dynamic loop: if lock is active but they tried to escape, bring activity back to front
                val intentActivity = Intent(this, LockActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(intentActivity)
            }
        }
    }

    override fun onInterrupt() {}
}
