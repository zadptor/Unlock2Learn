package com.example.model

import kotlinx.coroutines.flow.Flow

class QuestionRepository(private val questionDao: QuestionDao) {
    val allQuestions: Flow<List<CustomQuestion>> = questionDao.getAllQuestions()

    suspend fun getQuestionsForTopicAndAge(topic: String, childAge: Int): List<CustomQuestion> {
        return questionDao.getQuestionsForTopicAndAge(topic, childAge)
    }

    suspend fun insert(question: CustomQuestion) {
        questionDao.insertQuestion(question)
    }

    suspend fun deleteById(id: Int) {
        questionDao.deleteQuestionById(id)
    }
}
