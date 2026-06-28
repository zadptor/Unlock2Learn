package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import android.provider.Settings
import android.content.Intent
import android.content.ComponentName
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppConfig
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboardScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCustomQuestions: () -> Unit
) {
    val profile by viewModel.childProfile.collectAsStateWithLifecycle()
    val config by viewModel.appConfig.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showConfigDialog by remember { mutableStateOf(false) }
    
    val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
    var isLockEnabled by remember { mutableStateOf(prefs.getBoolean("lock_enabled", false)) }
    
    fun isAccessibilityEnabled(): Boolean {
        val expectedComponentName = ComponentName(context, "com.example.service.AppBlockerService")
        val enabledServicesSetting = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabledServicesSetting.contains(expectedComponentName.flattenToString())
    }
    
    val isServiceEnabled = remember { isAccessibilityEnabled() }
    
    val hasOverlayPermission = remember { com.example.service.OverlayPermissionHelper.hasOverlayPermission(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Parent Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showConfigDialog = true },
                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                text = { Text("Adjust Settings") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Child: ${profile.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Current Level: ${profile.level}")
                    Text("Current XP: ${profile.xp}")
                    Text("Learning Streak: ${profile.streak} Days")
                    Text("Quizzes Completed: ${profile.recentQuizzesTaken}")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Screen Time Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Time Remaining: ${profile.remainingScreenTimeMinutes} minutes", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.decreaseTime(profile.remainingScreenTimeMinutes, context) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Lock Device Now (0 mins)")
                    }
                }
            }
            
            if (!hasOverlayPermission) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, contentDescription = "Lock", tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Overlay Permission Required", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("The Time-Up Lock Screen feature requires permission to draw over other apps.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(onClick = {
                            context.startActivity(com.example.service.OverlayPermissionHelper.getPermissionIntent(context))
                        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                            Text("Enable Overlay Permission")
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = "Lock", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Strict App Blocking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Prevents child from opening other apps when screen time is zero.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (!isServiceEnabled) {
                        Button(onClick = {
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        }) {
                            Text("Enable Accessibility Permission")
                        }
                    } else {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Switch(
                                checked = isLockEnabled,
                                onCheckedChange = { 
                                    isLockEnabled = it
                                    prefs.edit().putBoolean("lock_enabled", it).apply()
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isLockEnabled) "App Blocking Active" else "App Blocking Inactive")
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = "Premium", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Premium AI Tutor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (config.isPremiumActivated) {
                        Text("Status: Active", color = MaterialTheme.colorScheme.primary)
                        Text("The intelligent AI Tutor replaces standard quizzes with personalized conversational learning.")
                    } else {
                        Text("Upgrade to Premium to unlock our intelligent AI Tutor. The tutor dynamically adjusts to your child's age and level for interactive learning sessions.")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                viewModel.updateConfig(config.copy(isPremiumActivated = true, useAiTutor = true))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Mock Unlock Premium (\$9.99/mo)")
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Custom Questions Bank", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Add your own questions based on topic and age level to be prioritized over AI generated ones.")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onNavigateToCustomQuestions,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Manage Custom Questions")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Learning Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Topic: ${config.topic}")
                    Text("Difficulty Age: ${config.childAge} years")
                    Text("Reward: +${config.timeRewardMinutes} mins")
                    if (config.isPremiumActivated) {
                        Text("Learning Mode: ${if (config.useAiTutor) "AI Tutor Chat" else "Standard Quiz"}")
                    } else {
                        Text("Questions per Quiz: ${config.questionsPerQuiz}")
                        Text("Required Score: ${config.requiredScore}%")
                    }
                }
            }
        }
    }

    if (showConfigDialog) {
        ConfigDialog(
            currentConfig = config,
            onDismiss = { showConfigDialog = false },
            onSave = { newConfig ->
                viewModel.updateConfig(newConfig)
                showConfigDialog = false
            }
        )
    }
}

@Composable
fun ConfigDialog(
    currentConfig: AppConfig,
    onDismiss: () -> Unit,
    onSave: (AppConfig) -> Unit
) {
    var topic by remember { mutableStateOf(currentConfig.topic) }
    var age by remember { mutableFloatStateOf(currentConfig.childAge.toFloat()) }
    var reward by remember { mutableFloatStateOf(currentConfig.timeRewardMinutes.toFloat()) }
    var useAiTutor by remember { mutableStateOf(currentConfig.useAiTutor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic (e.g. Science, Math)") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Target Age Level: ${age.toInt()} yrs")
                Slider(
                    value = age,
                    onValueChange = { age = it },
                    valueRange = 5f..16f,
                    steps = 10
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Reward Time: ${reward.toInt()} mins")
                Slider(
                    value = reward,
                    onValueChange = { reward = it },
                    valueRange = 10f..120f,
                    steps = 11
                )
                if (currentConfig.isPremiumActivated) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(
                            checked = useAiTutor,
                            onCheckedChange = { useAiTutor = it }
                        )
                        Text("Use Agentic AI Tutor")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(currentConfig.copy(
                        topic = topic,
                        childAge = age.toInt(),
                        timeRewardMinutes = reward.toInt(),
                        useAiTutor = useAiTutor
                    ))
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
