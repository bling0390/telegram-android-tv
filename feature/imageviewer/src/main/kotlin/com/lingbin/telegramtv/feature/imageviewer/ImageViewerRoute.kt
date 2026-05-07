package com.lingbin.telegramtv.feature.imageviewer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lingbin.telegramtv.core.designsystem.TvPrimaryButton
import com.lingbin.telegramtv.core.designsystem.TvScreen
import com.lingbin.telegramtv.core.domain.MediaRepository
import com.lingbin.telegramtv.core.model.MediaContent
import com.lingbin.telegramtv.core.model.MediaFilter
import com.lingbin.telegramtv.core.model.MediaItem

@Composable
fun ImageViewerRoute(
    chatId: Long,
    messageId: Long,
    initialIndex: Int,
    mediaRepository: MediaRepository,
    onBack: () -> Unit,
) {
    var currentIndex by remember { mutableStateOf(initialIndex) }
    var images by remember { mutableStateOf(emptyList<MediaItem>()) }

    LaunchedEffect(chatId, messageId) {
        images = mediaRepository.getAdjacentMedia(
            chatId = chatId,
            messageId = messageId,
            type = MediaFilter.Images,
        )
        currentIndex = images.indexOfFirst { it.messageId == messageId }.takeIf { it >= 0 } ?: 0
    }

    val current = images.getOrNull(currentIndex)

    TvScreen(
        title = "图片详情",
        actions = {
            TvPrimaryButton(text = "返回", onClick = onBack)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when (current?.content) {
                        is MediaContent.Image -> "DEMO IMAGE"
                        null -> "正在加载图片"
                        else -> "媒体类型不匹配"
                    },
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
            Text(
                text = current?.caption ?: "图片信息加载中",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "${currentIndex + 1} / ${images.size.coerceAtLeast(1)}",
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TvPrimaryButton(
                    text = "上一张",
                    onClick = { currentIndex = (currentIndex - 1).coerceAtLeast(0) },
                )
                TvPrimaryButton(
                    text = "下一张",
                    onClick = { currentIndex = (currentIndex + 1).coerceAtMost(images.lastIndex.coerceAtLeast(0)) },
                )
            }
        }
    }
}
