package com.profilediscovery.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.profilediscovery.data.local.dao.CachedProfileDao
import com.profilediscovery.data.local.dao.FavoriteDao
import com.profilediscovery.data.local.dao.ProfileDao
import com.profilediscovery.data.local.dao.UserDao
import com.profilediscovery.data.local.entity.CachedProfileEntity
import com.profilediscovery.data.local.entity.FavoriteEntity
import com.profilediscovery.data.local.entity.ProfileEntity
import com.profilediscovery.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ProfileEntity::class,
        FavoriteEntity::class,
        CachedProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun profileDao(): ProfileDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun cachedProfileDao(): CachedProfileDao

    companion object {
        const val DATABASE_NAME = "profile_discovery.db"
    }
}
