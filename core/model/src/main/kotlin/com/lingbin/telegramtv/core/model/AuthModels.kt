package com.lingbin.telegramtv.core.model

sealed interface AuthState {
    data object Checking : AuthState
    data object LoggedIn : AuthState
    data object LoggedOut : AuthState
    data class Error(val message: String) : AuthState
}

data class QrLoginSession(
    val link: String,
    val expiresAtEpochMs: Long,
)
