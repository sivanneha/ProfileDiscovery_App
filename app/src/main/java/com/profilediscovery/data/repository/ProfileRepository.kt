package com.profilediscovery.data.repository

import com.profilediscovery.common.Resource
import com.profilediscovery.data.local.dao.ProfileDao
import com.profilediscovery.data.local.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val profileDao: ProfileDao
) {
    fun observeProfile(userId: Long): Flow<ProfileEntity?> = profileDao.observeProfile(userId)

    suspend fun getProfile(userId: Long): ProfileEntity? = profileDao.getProfile(userId)

    suspend fun saveProfile(profile: ProfileEntity): Resource<Unit> {
        return try {
            profileDao.upsert(profile)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Could not save profile. Please try again.")
        }
    }
}
