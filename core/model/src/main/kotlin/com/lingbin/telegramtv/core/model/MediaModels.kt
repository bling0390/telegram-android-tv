package com.lingbin.telegramtv.core.model

data class MediaItem(
    val messageId: Long,
    val chatId: Long,
    val type: MediaType,
    val dateEpochMs: Long,
    val senderName: String?,
    val caption: String?,
    val thumb: ImageSource?,
    val preview: ImageSource?,
    val content: MediaContent,
)

enum class MediaType {
    Image,
    Video,
    Text,
    File,
}

enum class MediaFilter {
    All,
    Images,
    Videos,
    Text,
    Files,
}

data class ImageSource(
    val url: String,
    val width: Int? = null,
    val height: Int? = null,
)

sealed interface MediaContent {
    data class Image(val url: String) : MediaContent
    data class Video(val url: String, val durationMs: Long) : MediaContent
    data class Text(val text: String) : MediaContent
    data class File(val fileName: String, val mimeType: String?) : MediaContent
}
