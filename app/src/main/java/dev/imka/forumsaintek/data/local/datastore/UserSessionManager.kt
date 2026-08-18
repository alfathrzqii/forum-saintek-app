package dev.imka.forumsaintek.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.imka.forumsaintek.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")

class UserSessionManager(private val context: Context) {

    companion object {
        val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_FULL_NAME = stringPreferencesKey("full_name")
        val KEY_EMAIL = stringPreferencesKey("email")
        val KEY_PRODI = stringPreferencesKey("prodi")
        val KEY_ROLE = stringPreferencesKey("role")
        val KEY_CUSTOM_BASE_URL = stringPreferencesKey("custom_base_url")

        const val DEFAULT_BASE_URL = "https://api.forumsaintek.my.id/api"
    }

    val accessTokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_ACCESS_TOKEN]
    }

    val refreshTokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_REFRESH_TOKEN]
    }

    val currentUserFlow: Flow<User?> = context.dataStore.data.map { preferences ->
        val id = preferences[KEY_USER_ID] ?: return@map null
        val username = preferences[KEY_USERNAME] ?: ""
        val fullName = preferences[KEY_FULL_NAME] ?: ""
        val email = preferences[KEY_EMAIL] ?: ""
        val prodi = preferences[KEY_PRODI] ?: ""
        val role = preferences[KEY_ROLE] ?: "USER"
        User(
            id = id,
            username = username,
            fullName = fullName,
            email = email,
            prodi = prodi,
            role = role,
            createdAt = ""
        )
    }

    val baseUrlFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_CUSTOM_BASE_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_BASE_URL
    }

    suspend fun getAccessToken(): String? {
        return context.dataStore.data.firstOrNull()?.get(KEY_ACCESS_TOKEN)
    }

    suspend fun getRefreshToken(): String? {
        return context.dataStore.data.firstOrNull()?.get(KEY_REFRESH_TOKEN)
    }

    suspend fun getBaseUrl(): String {
        return context.dataStore.data.firstOrNull()?.get(KEY_CUSTOM_BASE_URL)?.takeIf { it.isNotBlank() } ?: DEFAULT_BASE_URL
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String? = null) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ACCESS_TOKEN] = accessToken
            if (refreshToken != null) {
                preferences[KEY_REFRESH_TOKEN] = refreshToken
            }
        }
    }

    suspend fun saveUser(user: User) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_ID] = user.id
            preferences[KEY_USERNAME] = user.username
            preferences[KEY_FULL_NAME] = user.fullName
            preferences[KEY_EMAIL] = user.email
            preferences[KEY_PRODI] = user.prodi
            preferences[KEY_ROLE] = user.role
        }
    }

    suspend fun setCustomBaseUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_CUSTOM_BASE_URL] = url.trim().trimEnd('/')
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.remove(KEY_ACCESS_TOKEN)
            preferences.remove(KEY_REFRESH_TOKEN)
            preferences.remove(KEY_USER_ID)
            preferences.remove(KEY_USERNAME)
            preferences.remove(KEY_FULL_NAME)
            preferences.remove(KEY_EMAIL)
            preferences.remove(KEY_PRODI)
            preferences.remove(KEY_ROLE)
        }
    }
}
