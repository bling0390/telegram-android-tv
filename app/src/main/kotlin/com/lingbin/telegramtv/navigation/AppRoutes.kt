package com.lingbin.telegramtv.navigation

import android.net.Uri

object AppRoutes {
    const val Bootstrap = "bootstrap"
    const val QrLogin = "qr_login"
    const val Home = "home"
    const val Settings = "settings"
}

object RoutePatterns {
    const val MediaFeed = "media_feed/{chatId}?title={title}"
    const val ImageViewer = "image_viewer/{chatId}/{messageId}?index={index}"
    const val VideoPlayer = "video_player/{chatId}/{messageId}?index={index}"
}

object AppDirections {
    fun mediaFeed(chatId: Long, title: String): String {
        return "media_feed/$chatId?title=${Uri.encode(title)}"
    }

    fun imageViewer(chatId: Long, messageId: Long, index: Int): String {
        return "image_viewer/$chatId/$messageId?index=$index"
    }

    fun videoPlayer(chatId: Long, messageId: Long, index: Int): String {
        return "video_player/$chatId/$messageId?index=$index"
    }
}
