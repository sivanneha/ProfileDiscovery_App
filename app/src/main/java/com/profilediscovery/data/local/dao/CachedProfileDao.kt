package com.profilediscovery.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.profilediscovery.data.local.entity.CachedProfileEntity

@Dao
interface CachedProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<CachedProfileEntity>)

    @Query("SELECT * FROM cached_discovery_profiles ORDER BY fetchedAtMillis DESC")
    suspend fun getAll(): List<CachedProfileEntity>

    @Query("DELETE FROM cached_discovery_profiles")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(profiles: List<CachedProfileEntity>) {
        clear()
        insertAll(profiles)
    }
}
