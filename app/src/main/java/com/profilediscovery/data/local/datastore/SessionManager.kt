package com.profilediscovery.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "profile_discovery_prefs")

/**
 * Session Management (logged-in user id) + the Dark Mode toggle both live
 * here on top of Jetpack DataStore, which is the modern, crash-safe
 * replacement for SharedPreferences and satisfies the "Local Storage" /
 * "Settings" requirements together.
 */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val LOGGED_IN_USER_ID = longPreferencesKey("logged_in_user_id")
        val LOGGED_IN_EMAIL = stringPreferencesKey("logged_in_email")
        val DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map {
        (it[Keys.LOGGED_IN_USER_ID] ?: -1L) > 0L
    }

    val currentUserId: Flow<Long> = context.dataStore.data.map {
        it[Keys.LOGGED_IN_USER_ID] ?: -1L
    }

    val currentUserEmail: Flow<String?> = context.dataStore.data.map {
        it[Keys.LOGGED_IN_EMAIL]
    }

    val isDarkModeEnabled: Flow<Boolean> = context.dataStore.data.map {
        it[Keys.DARK_MODE] ?: false
    }

    suspend fun startSession(userId: Long, email: String) {
        context.dataStore.edit {
            it[Keys.LOGGED_IN_USER_ID] = userId
            it[Keys.LOGGED_IN_EMAIL] = email
        }
    }

    suspend fun endSession() {
        context.dataStore.edit {
            it.remove(Keys.LOGGED_IN_USER_ID)
            it.remove(Keys.LOGGED_IN_EMAIL)
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }
}
