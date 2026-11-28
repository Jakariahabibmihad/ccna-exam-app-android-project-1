package com.habib.android1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "domains")
data class DomainEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val blueprintV11Weight: Int,
    val blueprintV20Weight: Int
)
