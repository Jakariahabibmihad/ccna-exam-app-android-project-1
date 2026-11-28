package com.habib.android1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "labs")
data class LabEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val domainId: Int,
    val level: String,
    val description: String,
    val verifyCommands: String,
    val status: String = "NotStarted",
    val fileUri: String? = null,
    val notes: String = "",
    val minutes: Int = 0,
    val completedAt: String? = null,
    val source: String = "built-in"
)
