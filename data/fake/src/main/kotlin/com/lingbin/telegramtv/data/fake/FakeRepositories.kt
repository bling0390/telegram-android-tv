package com.lingbin.telegramtv.data.fake

import com.lingbin.telegramtv.core.domain.AppRepositories
import com.lingbin.telegramtv.core.domain.AuthRepository
import com.lingbin.telegramtv.core.domain.ChatRepository
import com.lingbin.telegramtv.core.domain.MediaRepository
import com.lingbin.telegramtv.core.domain.PlaybackRepository
import com.lingbin.telegramtv.core.model.AuthState
import com.lingbin.telegramtv.core.model.ChatSummary
import com.lingbin.telegramtv.core.model.ChatType
import com.lingbin.telegramtv.core.model.ImageSource
import com.lingbin.telegramtv.core.model.MediaContent
import com.lingbin.telegramtv.core.model.MediaFilter
import com.lingbin.telegramtv.core.model.MediaItem
import com.lingbin.telegramtv.core.model.MediaType
import com.lingbin.telegramtv.core.model.QrLoginSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

object FakeRepositoriesFactory {
    fun create(): AppRepositories {
        val media = DemoData.mediaItems()
        return AppRepositories(
            authRepository = FakeAuthRepository(),
            chatRepository = FakeChatRepository(DemoData.chats()),
            mediaRepository = FakeMediaRepository(media),
            playbackRepository = InMemoryPlaybackRepository(),
        )
    }
}

private class FakeAuthRepository : AuthRepository {
    private val authState = MutableStateFlow<AuthState>(AuthState.LoggedOut)

    override fun observeAuthState(): Flow<AuthState> = authState

    override suspend fun hasActiveSession(): Boolean {
        return authState.value == AuthState.LoggedIn
    }

    override suspend fun requestQrLogin(): QrLoginSession {
        return QrLoginSession(
            link = "tg://login?token=demo-tv-login-token",
            expiresAtEpochMs = System.currentTimeMillis() + 60_000L,
        )
    }

    override suspend fun confirmQrLogin() {
        authState.value = AuthState.LoggedIn
    }

    override suspend fun logout() {
        authState.value = AuthState.LoggedOut
    }

    override fun resetDemoSession() {
        authState.value = AuthState.LoggedIn
    }
}

private class FakeChatRepository(
    private val chats: List<ChatSummary>,
) : ChatRepository {
    override fun observeChats(): Flow<List<ChatSummary>> {
        return MutableStateFlow(chats)
    }
}

private class FakeMediaRepository(
    private val media: List<MediaItem>,
) : MediaRepository {
    override fun observeMedia(chatId: Long, filter: MediaFilter): Flow<List<MediaItem>> {
        return MutableStateFlow(media).map { items ->
            items
                .filter { it.chatId == chatId }
                .filter { item -> item.matches(filter) }
        }
    }

    override suspend fun getMediaDetail(chatId: Long, messageId: Long): MediaItem? {
        return media.firstOrNull { it.chatId == chatId && it.messageId == messageId }
    }

    override suspend fun getAdjacentMedia(
        chatId: Long,
        messageId: Long,
        type: MediaFilter,
    ): List<MediaItem> {
        return media
            .filter { it.chatId == chatId }
            .filter { it.matches(type) }
            .sortedBy { it.messageId }
    }

    private fun MediaItem.matches(filter: MediaFilter): Boolean {
        return when (filter) {
            MediaFilter.All -> true
            MediaFilter.Images -> type == MediaType.Image
            MediaFilter.Videos -> type == MediaType.Video
            MediaFilter.Text -> type == MediaType.Text
            MediaFilter.Files -> type == MediaType.File
        }
    }
}

private class InMemoryPlaybackRepository : PlaybackRepository {
    private val positions = mutableMapOf<Long, Long>()

    override suspend fun getResumePosition(messageId: Long): Long {
        return positions[messageId] ?: 0L
    }

    override suspend fun saveResumePosition(messageId: Long, positionMs: Long) {
        positions[messageId] = positionMs
    }
}

private object DemoData {
    fun chats(): List<ChatSummary> {
        return listOf(
            ChatSummary(
                chatId = 1001L,
                title = "Android TV Updates",
                avatarUrl = null,
                type = ChatType.Channel,
                lastMediaTimestamp = 1_775_000_000_000L,
                unreadCount = 8,
            ),
            ChatSummary(
                chatId = 1002L,
                title = "Family Media",
                avatarUrl = null,
                type = ChatType.Group,
                lastMediaTimestamp = 1_774_800_000_000L,
                unreadCount = 2,
            ),
            ChatSummary(
                chatId = 1003L,
                title = "Travel Videos",
                avatarUrl = null,
                type = ChatType.Channel,
                lastMediaTimestamp = 1_774_200_000_000L,
                unreadCount = 0,
            ),
        )
    }

    fun mediaItems(): List<MediaItem> {
        val base = listOf(
            MediaType.Image,
            MediaType.Video,
            MediaType.Text,
            MediaType.File,
            MediaType.Image,
            MediaType.Video,
            MediaType.Image,
            MediaType.Text,
            MediaType.File,
            MediaType.Image,
            MediaType.Video,
            MediaType.Image,
        )

        return chats().flatMap { chat ->
            base.mapIndexed { index, type ->
                val messageId = chat.chatId * 100 + index
                MediaItem(
                    messageId = messageId,
                    chatId = chat.chatId,
                    type = type,
                    dateEpochMs = 1_775_000_000_000L - index * 3_600_000L,
                    senderName = if (chat.type == ChatType.Group) "Demo User ${index + 1}" else chat.title,
                    caption = captionFor(type, index),
                    thumb = ImageSource(url = "demo://thumb/$messageId", width = 640, height = 360),
                    preview = ImageSource(url = "demo://preview/$messageId", width = 1280, height = 720),
                    content = contentFor(type, messageId, index),
                )
            }
        }
    }

    private fun captionFor(type: MediaType, index: Int): String {
        return when (type) {
            MediaType.Image -> "Image update ${index + 1}"
            MediaType.Video -> "Video clip ${index + 1}"
            MediaType.Text -> "Short text message ${index + 1}"
            MediaType.File -> "Attachment ${index + 1}"
        }
    }

    private fun contentFor(type: MediaType, messageId: Long, index: Int): MediaContent {
        return when (type) {
            MediaType.Image -> MediaContent.Image(url = "demo://image/$messageId")
            MediaType.Video -> MediaContent.Video(
                url = "demo://video/$messageId",
                durationMs = 120_000L + index * 10_000L,
            )
            MediaType.Text -> MediaContent.Text(
                text = "This is a media-first Telegram TV text preview for item ${index + 1}.",
            )
            MediaType.File -> MediaContent.File(
                fileName = "telegram-tv-sample-${index + 1}.pdf",
                mimeType = "application/pdf",
            )
        }
    }
}
