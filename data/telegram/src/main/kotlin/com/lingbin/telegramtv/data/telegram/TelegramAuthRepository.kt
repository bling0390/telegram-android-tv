package com.lingbin.telegramtv.data.telegram

import com.lingbin.telegramtv.core.domain.AuthRepository
import com.lingbin.telegramtv.core.model.AuthState
import com.lingbin.telegramtv.core.model.QrLoginSession
import com.lingbin.telegramtv.core.tdlib.TdAuthGateway
import kotlinx.coroutines.flow.Flow

class TelegramAuthRepository(
    private val authGateway: TdAuthGateway,
) : AuthRepository {
    init {
        authGateway.start()
    }

    override fun observeAuthState(): Flow<AuthState> {
        return authGateway.observeAuthState()
    }

    override suspend fun hasActiveSession(): Boolean {
        return authGateway.hasActiveSession()
    }

    override suspend fun requestQrLogin(): QrLoginSession {
        return authGateway.requestQrLogin()
    }

    override suspend fun confirmQrLogin() {
        // Real Telegram QR login completes through TDLib authorization updates.
    }

    override suspend fun logout() {
        authGateway.logout()
    }

    override fun resetDemoSession() = Unit
}
