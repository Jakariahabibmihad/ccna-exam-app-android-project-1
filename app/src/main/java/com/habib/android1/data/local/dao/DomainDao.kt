package com.habib.android1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.habib.android1.data.local.entity.DomainEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DomainDao {
    @Query("SELECT * FROM domains")
    fun getAllDomains(): Flow<List<DomainEntity>>

    @Query("SELECT * FROM domains")
    suspend fun getAllDomainsSync(): List<DomainEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDomains(domains: List<DomainEntity>)
}
