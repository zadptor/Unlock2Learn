package com.example.service

import android.app.Activity
import android.app.ActivityManager
import android.content.Context

/**
 * Helper class to manage Android App Pinning (Screen Pinning).
 * This locks the task so the user cannot exit without the proper unpinning sequence or device owner privileges.
 */
object AppPinningHelper {

    /**
     * Checks if a task is currently locked.
     */
    fun isTaskLocked(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return activityManager.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
    }

    /**
     * Starts app pinning for the given activity.
     */
    fun startLockTask(activity: Activity) {
        if (!isTaskLocked(activity)) {
            try {
                activity.startLockTask()
            } catch (e: Exception) {
                // Handle possible exceptions if app pinning fails or is restricted
                e.printStackTrace()
            }
        }
    }

    /**
     * Stops app pinning for the given activity.
     */
    fun stopLockTask(activity: Activity) {
        if (isTaskLocked(activity)) {
            try {
                activity.stopLockTask()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
