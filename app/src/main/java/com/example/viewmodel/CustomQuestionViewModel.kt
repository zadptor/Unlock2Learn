package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AppDatabase
import com.example.model.CustomQuestion
import com.example.model.QuestionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CustomQuestionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: QuestionRepository

    val uiState: StateFlow<List<CustomQuestion>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = QuestionRepository(database.questionDao())
        uiState = repository.allQuestions
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun addQuestion(topic: String, childAge: Int, question: String, options: List<String>, correctAnswerIndex: Int) {
        viewModelScope.launch {
            repository.insert(
                CustomQuestion(
                    topic = topic,
                    childAge = childAge,
                    question = question,
                    options = options,
                    correctAnswerIndex = correctAnswerIndex
                )
            )
        }
    }

    fun deleteQuestion(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}
