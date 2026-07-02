package com.profilediscovery.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.profilediscovery.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE profileId = :profileId")
    suspend fun deleteById(profileId: String)

    @Query("SELECT * FROM favorites ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE profileId = :profileId)")
    fun observeIsFavorite(profileId: String): Flow<Boolean>

    @Query("SELECT profileId FROM favorites")
    suspend fun getAllIds(): List<String>
}
