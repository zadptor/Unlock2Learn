package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.CustomQuestionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomQuestionScreen(
    viewModel: CustomQuestionViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val questions by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Custom Questions") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Text("+", style = MaterialTheme.typography.titleLarge)
            }
        }
    ) { innerPadding ->
        if (questions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No custom questions added yet.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(questions) { question ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Topic: ${question.topic} | Age: ${question.childAge}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(question.question, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                val ans = if (question.correctAnswerIndex in question.options.indices) question.options[question.correctAnswerIndex] else "N/A"
                                Text("Answer: $ans", style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { viewModel.deleteQuestion(question.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddQuestionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { topic, age, q, options, correctIdx ->
                viewModel.addQuestion(topic, age, q, options, correctIdx)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AddQuestionDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, String, List<String>, Int) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("8") }
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    var opt4 by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Question") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic (e.g., Math)") })
                OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Target Age Level") })
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question") })
                
                Text("Options:", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Option 1") })
                OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Option 2") })
                OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("Option 3") })
                OutlinedTextField(value = opt4, onValueChange = { opt4 = it }, label = { Text("Option 4") })

                Text("Correct Option Index (0-3):", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1, 2, 3).forEach { i ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = correctIdx == i, onClick = { correctIdx = i })
                            Text((i + 1).toString())
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val ageInt = age.toIntOrNull() ?: 8
                    val options = listOf(opt1, opt2, opt3, opt4).filter { it.isNotBlank() }
                    if (topic.isNotBlank() && question.isNotBlank() && options.isNotEmpty()) {
                        val finalIdx = if (correctIdx in options.indices) correctIdx else 0
                        onAdd(topic, ageInt, question, options, finalIdx)
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
