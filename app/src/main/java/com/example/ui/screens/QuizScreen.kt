package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: MainViewModel,
    onQuizComplete: () -> Unit,
    onClose: () -> Unit
) {
    val questions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingQuiz.collectAsStateWithLifecycle()
    val config by viewModel.appConfig.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var quizFinished by remember { mutableStateOf(false) }
    var answerChecked by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.fetchQuiz(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Learning Challenge") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isGenerating) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Generating questions using AI...")
                }
            }
        } else if (questions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Failed to load quiz. Please try again.")
            }
        } else if (quizFinished) {
            val passScore = config.requiredScore
            val percent = (score.toFloat() / questions.size) * 100
            val passed = percent >= passScore

            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (passed) "Awesome Job!" else "Keep Trying!",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "You scored ${percent.toInt()}%",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "(${score} / ${questions.size} correct)",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(32.dp))
                
                if (passed) {
                    Text(
                        text = "You unlocked +${config.timeRewardMinutes} minutes of screen time!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = {
                            viewModel.completeQuizAndReward(context)
                            onQuizComplete()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("claim_reward_button")
                    ) {
                        Text("Claim Reward")
                    }
                } else {
                    Text(
                        text = "You need ${passScore}% to unlock time.",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text("Back to Dashboard")
                    }
                }
            }
        } else {
            val currentQ = questions[currentQuestionIndex]

            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (currentQuestionIndex.toFloat() / questions.size) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Question ${currentQuestionIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = currentQ.question,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                if (currentQ.type == com.example.model.QuestionType.MULTIPLE_CHOICE) {
                    currentQ.options.forEach { option ->
                        val isSelected = selectedAnswer == option
                        val isCorrect = option == currentQ.correctAnswer
                        
                        val backgroundColor = when {
                            !answerChecked && isSelected -> MaterialTheme.colorScheme.primaryContainer
                            answerChecked && isCorrect -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                            answerChecked && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .selectable(
                                    selected = isSelected,
                                    onClick = { if (!answerChecked) selectedAnswer = option }
                                ),
                            colors = CardDefaults.cardColors(containerColor = backgroundColor),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { if (!answerChecked) selectedAnswer = option },
                                    enabled = !answerChecked
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = option, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = selectedAnswer ?: "",
                        onValueChange = { if (!answerChecked) selectedAnswer = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Your Answer") },
                        enabled = !answerChecked,
                        singleLine = true,
                        isError = answerChecked && !selectedAnswer.equals(currentQ.correctAnswer, ignoreCase = true)
                    )
                    if (answerChecked) {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (selectedAnswer.equals(currentQ.correctAnswer, ignoreCase = true)) {
                            Text("Correct!", color = Color(0xFF4CAF50), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Incorrect. The correct answer is: ${currentQ.correctAnswer}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                if (!answerChecked) {
                    Button(
                        onClick = { answerChecked = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        enabled = !selectedAnswer.isNullOrBlank()
                    ) {
                        Text("Check Answer")
                    }
                } else {
                    Button(
                        onClick = {
                            if (selectedAnswer.equals(currentQ.correctAnswer, ignoreCase = true)) score++
                            if (currentQuestionIndex < questions.size - 1) {
                                currentQuestionIndex++
                                selectedAnswer = null
                                answerChecked = false
                            } else {
                                quizFinished = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(if (currentQuestionIndex < questions.size - 1) "Next Question" else "See Results")
                    }
                }
            }
        }
    }
}
