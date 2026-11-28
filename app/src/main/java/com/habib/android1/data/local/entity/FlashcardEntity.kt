package com.habib.android1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val domainId: Int,
    val question: String,
    val answer: String,
    val box: Int = 1,
    val nextReview: String,
    val timesCorrect: Int = 0,
    val timesWrong: Int = 0,
    val lastReviewed: String? = null,
    val source: String = "built-in"
)
