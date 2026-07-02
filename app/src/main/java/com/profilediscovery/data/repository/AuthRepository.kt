package com.profilediscovery.data.repository

import com.profilediscovery.common.PasswordHasher
import com.profilediscovery.common.Resource
import com.profilediscovery.data.local.dao.UserDao
import com.profilediscovery.data.local.datastore.SessionManager
import com.profilediscovery.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {
    val isLoggedIn: Flow<Boolean> = sessionManager.isLoggedIn
    val currentUserId: Flow<Long> = sessionManager.currentUserId

    suspend fun register(
        email: String,
        password: String,
        securityAnswer: String
    ): Resource<Long> {
        return try {
            if (userDao.countByEmail(email) > 0) {
                return Resource.Error("An account with this email already exists.")
            }
            val userId = userDao.register(
                UserEntity(
                    email = email,
                    hashedPassword = PasswordHasher.hash(password),
                    securityAnswer = securityAnswer.trim().lowercase()
                )
            )
            sessionManager.startSession(userId, email)
            Resource.Success(userId)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Registration failed. Please try again.")
        }
    }

    suspend fun login(email: String, password: String): Resource<Long> {
        return try {
            val user = userDao.findByEmail(email)
                ?: return Resource.Error("No account found for this email.")
            if (!PasswordHasher.matches(password, user.hashedPassword)) {
                return Resource.Error("Incorrect password. Please try again.")
            }
            sessionManager.startSession(user.userId, user.email)
            Resource.Success(user.userId)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Login failed. Please try again.")
        }
    }

    /**
     * Simplified "Forgot Password" flow: validates the user's security
     * answer (set at registration) and resets the password directly.
     * In a real backend this step would instead trigger an emailed reset
     * link/OTP - documented as an assumption in the README.
     */
    suspend fun resetPassword(
        email: String,
        securityAnswer: String,
        newPassword: String
    ): Resource<Unit> {
        return try {
            val user = userDao.findByEmail(email)
                ?: return Resource.Error("No account found for this email.")
            if (user.securityAnswer != securityAnswer.trim().lowercase()) {
                return Resource.Error("Security answer is incorrect.")
            }
            userDao.update(user.copy(hashedPassword = PasswordHasher.hash(newPassword)))
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Password reset failed. Please try again.")
        }
    }

    suspend fun logout() = sessionManager.endSession()
}
