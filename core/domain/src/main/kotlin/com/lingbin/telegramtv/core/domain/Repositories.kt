package com.lingbin.telegramtv.core.domain

import com.lingbin.telegramtv.core.model.AuthState
import com.lingbin.telegramtv.core.model.ChatSummary
import com.lingbin.telegramtv.core.model.MediaFilter
import com.lingbin.telegramtv.core.model.MediaItem
import com.lingbin.telegramtv.core.model.QrLoginSession
import kotlinx.coroutines.flow.Flow

data class AppRepositories(
    val authRepository: AuthRepository,
    val chatRepository: ChatRepository,
    val mediaRepository: MediaRepository,
    val playbackRepository: PlaybackRepository,
)

interface AuthRepository {
    fun observeAuthState(): Flow<AuthState>
    suspend fun hasActiveSession(): Boolean
    suspend fun requestQrLogin(): QrLoginSession
    suspend fun confirmQrLogin()
    suspend fun logout()
    fun resetDemoSession()
}

interface ChatRepository {
    fun observeChats(): Flow<List<ChatSummary>>
}

interface MediaRepository {
    fun observeMedia(chatId: Long, filter: MediaFilter): Flow<List<MediaItem>>
    suspend fun getMediaDetail(chatId: Long, messageId: Long): MediaItem?
    suspend fun getAdjacentMedia(chatId: Long, messageId: Long, type: MediaFilter): List<MediaItem>
}

interface PlaybackRepository {
    suspend fun getResumePosition(messageId: Long): Long
    suspend fun saveResumePosition(messageId: Long, positionMs: Long)
}
