package com.ethicalhacking.core.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.authStore by preferencesDataStore(name = "auth")

class AuthRepository(private val context: Context) {

    private object Keys {
        val USER_ID       = stringPreferencesKey("user_id")
        val DISPLAY_NAME  = stringPreferencesKey("display_name")
        val AVATAR_EMOJI  = stringPreferencesKey("avatar_emoji")
        val AUTH_TYPE     = stringPreferencesKey("auth_type")
        val ACCESS_TOKEN  = stringPreferencesKey("access_token")
        val TOKEN_EXPIRES = longPreferencesKey("token_expires_at")
    }

    val currentUser: Flow<AuthUser> = context.authStore.data.map { prefs ->
        AuthUser(
            userId       = prefs[Keys.USER_ID] ?: generateAndSaveUserId(),
            displayName  = prefs[Keys.DISPLAY_NAME] ?: "Hacker",
            avatarEmoji  = prefs[Keys.AVATAR_EMOJI] ?: "🐱‍💻",
            authType     = AuthType.valueOf(prefs[Keys.AUTH_TYPE] ?: AuthType.ANONYMOUS.name),
            accessToken  = prefs[Keys.ACCESS_TOKEN],
            tokenExpiresAt = prefs[Keys.TOKEN_EXPIRES] ?: 0L,
        )
    }

    val userId: Flow<String> = currentUser.map { it.userId }

    suspend fun setDisplayName(name: String) {
        context.authStore.edit { it[Keys.DISPLAY_NAME] = name }
    }

    suspend fun setAvatar(emoji: String) {
        context.authStore.edit { it[Keys.AVATAR_EMOJI] = emoji }
    }

    suspend fun saveToken(token: String, expiresAt: Long) {
        context.authStore.edit {
            it[Keys.ACCESS_TOKEN]  = token
            it[Keys.TOKEN_EXPIRES] = expiresAt
        }
    }

    suspend fun signOut() {
        context.authStore.edit {
            it.remove(Keys.ACCESS_TOKEN)
            it.remove(Keys.TOKEN_EXPIRES)
            it[Keys.AUTH_TYPE] = AuthType.ANONYMOUS.name
        }
    }

    val isTokenValid: Flow<Boolean> = currentUser.map { user ->
        user.accessToken != null && user.tokenExpiresAt > System.currentTimeMillis()
    }

    private suspend fun generateAndSaveUserId(): String {
        val id = UUID.randomUUID().toString()
        context.authStore.edit { it[Keys.USER_ID] = id }
        return id
    }
}
