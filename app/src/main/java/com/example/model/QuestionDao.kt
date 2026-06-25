package com.example.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM custom_questions ORDER BY id DESC")
    fun getAllQuestions(): Flow<List<CustomQuestion>>

    @Query("SELECT * FROM custom_questions WHERE topic = :topic AND childAge = :childAge")
    suspend fun getQuestionsForTopicAndAge(topic: String, childAge: Int): List<CustomQuestion>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: CustomQuestion)

    @Query("DELETE FROM custom_questions WHERE id = :id")
    suspend fun deleteQuestionById(id: Int)
}
