package com.ethicalhacking.core.auth

data class AuthUser(
    val userId: String,          // stable UUID generated on first launch
    val displayName: String = "Hacker",
    val avatarEmoji: String = "🐱‍💻",
    val authType: AuthType = AuthType.ANONYMOUS,
    val accessToken: String? = null,    // JWT from our backend (null = not synced yet)
    val tokenExpiresAt: Long = 0L,
)

enum class AuthType {
    ANONYMOUS,    // local UUID only — default for new users
    GOOGLE,       // linked Google account
    EMAIL,        // email + password (future)
}

sealed class AuthState {
    object Loading : AuthState()
    data class Authenticated(val user: AuthUser) : AuthState()
    object Unauthenticated : AuthState()
}
