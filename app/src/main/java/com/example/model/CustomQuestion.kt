package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_questions")
data class CustomQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String,
    val childAge: Int,
    val question: String,
    val options: List<String>, // Needs TypeConverter
    val correctAnswerIndex: Int
)
