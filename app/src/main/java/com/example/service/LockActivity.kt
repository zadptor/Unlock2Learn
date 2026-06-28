package com.example.service

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

/**
 * Optional activity to utilize App Pinning (startLockTask).
 */
class LockActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LockScreenUI(
                        onUnlock = {
                            AppPinningHelper.stopLockTask(this)
                            LockStateManager.setLocked(false)
                            finish()
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (LockStateManager.isLocked.value) {
            AppPinningHelper.startLockTask(this)
        } else {
            finish()
        }
    }

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Prevent back button from closing the locked activity
        if (!LockStateManager.isLocked.value) {
            super.onBackPressed()
        }
    }
}
