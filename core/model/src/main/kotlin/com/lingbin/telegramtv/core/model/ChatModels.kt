package com.lingbin.telegramtv.core.model

data class ChatSummary(
    val chatId: Long,
    val title: String,
    val avatarUrl: String?,
    val type: ChatType,
    val lastMediaTimestamp: Long?,
    val unreadCount: Int,
)

enum class ChatType {
    Channel,
    Group,
}
