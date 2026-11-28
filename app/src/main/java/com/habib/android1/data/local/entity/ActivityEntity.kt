package com.habib.android1.data.local.entity

import androidx.room.Entity

@Entity(tableName = "activity", primaryKeys = ["day", "kind"])
data class ActivityEntity(
    val day: String,
    val kind: String,
    val n: Int = 0
)
