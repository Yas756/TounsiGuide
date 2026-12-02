package com.tounsiguide.mobile.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

/** What we keep on the phone between two launches of the app. */
data class UserPreferences(
    val accessToken: String? = null,
    val tokenExpiresAt: Long = 0L,
    val displayName: String? = null,
    val isDarkMode: Boolean = false
) {
    /** Logged in = we have a token and it is not expired. */
    val isLoggedIn: Boolean
        get() = accessToken != null && System.currentTimeMillis() < tokenExpiresAt
}

/**
 * Local storage with Preferences DataStore (same pattern as the course "Dessert Release" codelab).
 * Stores the session (JWT + expiry + name) and the dark-mode choice as key-value pairs.
 */
class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val TOKEN_EXPIRES_AT = longPreferencesKey("token_expires_at")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    }

    /** Flow: every change in DataStore is emitted again, so the UI updates by itself. */
    val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            // A read error must not crash the app: we start from empty preferences.
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            UserPreferences(
                accessToken = preferences[ACCESS_TOKEN],
                tokenExpiresAt = preferences[TOKEN_EXPIRES_AT] ?: 0L,
                displayName = preferences[DISPLAY_NAME],
                isDarkMode = preferences[IS_DARK_MODE] ?: false
            )
        }

    suspend fun saveSession(token: String, expiresInSeconds: Long, displayName: String) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = token
            preferences[TOKEN_EXPIRES_AT] = System.currentTimeMillis() + expiresInSeconds * 1000
            preferences[DISPLAY_NAME] = displayName
        }
    }

    suspend fun saveDisplayName(displayName: String) {
        dataStore.edit { preferences -> preferences[DISPLAY_NAME] = displayName }
    }

    /** Logout: the token and name are removed; the dark-mode choice is kept. */
    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN)
            preferences.remove(TOKEN_EXPIRES_AT)
            preferences.remove(DISPLAY_NAME)
        }
    }

    suspend fun saveDarkMode(isDarkMode: Boolean) {
        dataStore.edit { preferences -> preferences[IS_DARK_MODE] = isDarkMode }
    }

    /** "Authorization" header value for protected calls, read once from DataStore. */
    suspend fun authorizationHeader(): String {
        val token = userPreferences.first().accessToken ?: ""
        return "Bearer $token"
    }
}
