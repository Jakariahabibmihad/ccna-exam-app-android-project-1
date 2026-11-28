package com.habib.android1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey val ref: String,
    val title: String,
    val blueprint: String,
    val domainV11: Int,
    val domainV20: Int,
    val completed: Boolean = false,
    val completedAt: String? = null
)
