package com.habib.android1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val startedAt: Long,
    val finishedAt: Long,
    val total: Int,
    val correct: Int,
    val durationSec: Int,
    val domainId: Int? = null
)
