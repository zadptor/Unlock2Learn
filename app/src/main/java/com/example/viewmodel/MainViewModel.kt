package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AppConfig
import com.example.model.ChildProfile
import com.example.model.Question
import com.example.api.generateQuiz
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import com.example.api.generateTutorResponse
import com.example.api.Content
import com.example.api.Part

data class ChatMessageUI(val isUser: Boolean, val text: String)

class MainViewModel : ViewModel() {
    private val _childProfile = MutableStateFlow(ChildProfile())
    val childProfile: StateFlow<ChildProfile> = _childProfile.asStateFlow()

    private val _appConfig = MutableStateFlow(AppConfig())
    val appConfig: StateFlow<AppConfig> = _appConfig.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<Question>>(emptyList())
    val quizQuestions: StateFlow<List<Question>> = _quizQuestions.asStateFlow()

    private val _isGeneratingQuiz = MutableStateFlow(false)
    val isGeneratingQuiz: StateFlow<Boolean> = _isGeneratingQuiz.asStateFlow()

    private val _tutorChatHistory = MutableStateFlow<List<Content>>(emptyList())
    private val _tutorChatHistoryUI = MutableStateFlow<List<ChatMessageUI>>(emptyList())
    val tutorChatHistoryUI: StateFlow<List<ChatMessageUI>> = _tutorChatHistoryUI.asStateFlow()

    private val _isTutorThinking = MutableStateFlow(false)
    val isTutorThinking: StateFlow<Boolean> = _isTutorThinking.asStateFlow()
    
    private val _tutorScore = MutableStateFlow(0)
    val tutorScore: StateFlow<Int> = _tutorScore.asStateFlow()

    fun resetTutor() {
        _tutorChatHistory.value = emptyList()
        _tutorChatHistoryUI.value = emptyList()
        _tutorScore.value = 0
    }

    fun sendTutorMessage(message: String) {
        viewModelScope.launch {
            // Add user message to UI
            _tutorChatHistoryUI.value = _tutorChatHistoryUI.value + ChatMessageUI(true, message)
            
            // Add user message to history
            val userContent = Content(role = "user", parts = listOf(Part(text = message)))
            _tutorChatHistory.value = _tutorChatHistory.value + userContent

            _isTutorThinking.value = true

            val systemInstruction = "You are an encouraging AI tutor for a ${_appConfig.value.childAge}-year-old child at level ${_childProfile.value.level}. " +
                "You are teaching: ${_appConfig.value.topic}. " +
                "Ask one question at a time. Wait for the child to answer. " +
                "If correct, say [CORRECT] somewhere in your response, praise them, and ask the next question. " +
                "If incorrect, explain gently and ask them to try again. Keep it brief and friendly."

            val responseText = generateTutorResponse(_tutorChatHistory.value, systemInstruction)
            
            if (responseText != null) {
                // Add tutor message to UI
                _tutorChatHistoryUI.value = _tutorChatHistoryUI.value + ChatMessageUI(false, responseText.replace("[CORRECT]", "").trim())
                
                // Add tutor message to history
                val tutorContent = Content(role = "model", parts = listOf(Part(text = responseText)))
                _tutorChatHistory.value = _tutorChatHistory.value + tutorContent

                if (responseText.contains("[CORRECT]")) {
                    _tutorScore.value = _tutorScore.value + 1
                }
            } else {
                _tutorChatHistoryUI.value = _tutorChatHistoryUI.value + ChatMessageUI(false, "Oops, I'm having trouble thinking right now.")
            }
            
            _isTutorThinking.value = false
        }
    }
    
    fun startTutorSession() {
        resetTutor()
        sendTutorMessage("Hello, I'm ready to learn!")
    }

    fun updateConfig(config: AppConfig) {
        _appConfig.value = config
    }

    fun decreaseTime(minutes: Int, context: android.content.Context) {
        val current = _childProfile.value.remainingScreenTimeMinutes
        val newTime = maxOf(0, current - minutes)
        _childProfile.value = _childProfile.value.copy(
            remainingScreenTimeMinutes = newTime
        )
        val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().putInt("remaining_time", newTime).apply()
        
        if (newTime <= 0 && prefs.getBoolean("lock_enabled", false)) {
            if (!com.example.service.LockStateManager.isLocked.value) {
                com.example.service.LockStateManager.setLocked(true)
                val intent = android.content.Intent(context, com.example.service.LockOverlayService::class.java)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }
    }

    fun completeQuizAndReward(context: android.content.Context) {
        val profile = _childProfile.value
        val config = _appConfig.value
        val newTime = profile.remainingScreenTimeMinutes + config.timeRewardMinutes
        _childProfile.value = profile.copy(
            remainingScreenTimeMinutes = newTime,
            xp = profile.xp + 50,
            recentQuizzesTaken = profile.recentQuizzesTaken + 1
        )
        context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
            .edit()
            .putInt("remaining_time", newTime)
            .apply()
            
        // Check for level up (every 100 xp)
        if (_childProfile.value.xp >= (_childProfile.value.level + 1) * 100) {
            _childProfile.value = _childProfile.value.copy(
                level = _childProfile.value.level + 1
            )
        }
    }

    fun loadPrefs(context: android.content.Context) {
        val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        val savedTime = prefs.getInt("remaining_time", 120)
        _childProfile.value = _childProfile.value.copy(remainingScreenTimeMinutes = savedTime)
    }

    fun fetchQuiz(context: android.content.Context) {
        viewModelScope.launch {
            _isGeneratingQuiz.value = true
            val config = _appConfig.value
            
            val database = com.example.model.AppDatabase.getDatabase(context)
            val repository = com.example.model.QuestionRepository(database.questionDao())
            val customQuestions = repository.getQuestionsForTopicAndAge(config.topic, config.childAge)
            
            val parsedQuestions = mutableListOf<Question>()
            
            if (customQuestions.isNotEmpty()) {
                customQuestions.forEach {
                    // Safe check for options size
                    val correctAns = if (it.correctAnswerIndex in it.options.indices) it.options[it.correctAnswerIndex] else it.options.firstOrNull() ?: ""
                    parsedQuestions.add(Question(it.question, it.options, correctAns))
                }
                _quizQuestions.value = parsedQuestions.shuffled().take(config.questionsPerQuiz)
                _isGeneratingQuiz.value = false
                return@launch
            }

            val responseText = generateQuiz(config.topic, config.childAge, config.questionsPerQuiz)
            
            if (responseText != null) {
                try {
                    val jsonArray = JSONArray(responseText)
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val q = obj.getString("question")
                        val typeStr = if (obj.has("type")) obj.getString("type") else "MULTIPLE_CHOICE"
                        val type = if (typeStr == "TEXT_INPUT") com.example.model.QuestionType.TEXT_INPUT else com.example.model.QuestionType.MULTIPLE_CHOICE
                        
                        val optArray = obj.getJSONArray("options")
                        val opts = mutableListOf<String>()
                        for (j in 0 until optArray.length()) {
                            opts.add(optArray.getString(j))
                        }
                        val a = obj.getString("correctAnswer")
                        parsedQuestions.add(Question(q, opts, a, type))
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
            
            // Fallback if parsing failed or response is null
            if (parsedQuestions.isEmpty()) {
                parsedQuestions.add(Question("What is 2 + 2?", listOf("3", "4", "5", "6"), "4", com.example.model.QuestionType.MULTIPLE_CHOICE))
                parsedQuestions.add(Question("What color is the sky?", listOf(), "Blue", com.example.model.QuestionType.TEXT_INPUT))
            }
            
            _quizQuestions.value = parsedQuestions.take(config.questionsPerQuiz)
            _isGeneratingQuiz.value = false
        }
    }
}
