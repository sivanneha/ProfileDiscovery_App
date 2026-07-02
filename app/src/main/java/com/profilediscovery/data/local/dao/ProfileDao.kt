package com.profilediscovery.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.profilediscovery.data.local.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: ProfileEntity)

    @Query("SELECT * FROM own_profile WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: Long): Flow<ProfileEntity?>

    @Query("SELECT * FROM own_profile WHERE userId = :userId LIMIT 1")
    suspend fun getProfile(userId: Long): ProfileEntity?

    @Query("DELETE FROM own_profile WHERE userId = :userId")
    suspend fun delete(userId: Long)
}
