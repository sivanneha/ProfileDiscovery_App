package com.profilediscovery.di

import android.content.Context
import androidx.room.Room
import com.profilediscovery.data.local.AppDatabase
import com.profilediscovery.data.local.dao.CachedProfileDao
import com.profilediscovery.data.local.dao.FavoriteDao
import com.profilediscovery.data.local.dao.ProfileDao
import com.profilediscovery.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideProfileDao(db: AppDatabase): ProfileDao = db.profileDao()

    @Provides
    fun provideFavoriteDao(db: AppDatabase): FavoriteDao = db.favoriteDao()

    @Provides
    fun provideCachedProfileDao(db: AppDatabase): CachedProfileDao = db.cachedProfileDao()
}
