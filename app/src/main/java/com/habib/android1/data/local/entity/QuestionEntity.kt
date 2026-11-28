package com.habib.android1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val domainId: Int,
    val topicRef: String,
    val questionText: String,
    val optionsJson: String,
    val answerJson: String,
    val explanation: String,
    val blueprint: String,
    val source: String = "built-in"
)
