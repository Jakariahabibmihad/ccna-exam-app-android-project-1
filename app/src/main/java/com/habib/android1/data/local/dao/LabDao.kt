package com.habib.android1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habib.android1.data.local.entity.LabEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LabDao {
    @Query("SELECT * FROM labs")
    fun getAllLabs(): Flow<List<LabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabs(labs: List<LabEntity>)

    @Update
    suspend fun updateLab(lab: LabEntity)

    @Query("SELECT * FROM labs WHERE source = 'built-in'")
    suspend fun getBuiltInLabs(): List<LabEntity>
}
