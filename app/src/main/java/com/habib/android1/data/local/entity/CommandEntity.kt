package com.habib.android1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "commands")
data class CommandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val device: String,
    val mode: String,
    val command: String,
    val description: String
)
