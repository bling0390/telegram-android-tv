package com.lingbin.telegramtv.feature.videoplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lingbin.telegramtv.core.designsystem.TvPrimaryButton
import com.lingbin.telegramtv.core.designsystem.TvScreen
import com.lingbin.telegramtv.core.domain.MediaRepository
import com.lingbin.telegramtv.core.domain.PlaybackRepository
import com.lingbin.telegramtv.core.model.MediaContent
import com.lingbin.telegramtv.core.model.MediaItem
import kotlinx.coroutines.launch

@Composable
fun VideoPlayerRoute(
    chatId: Long,
    messageId: Long,
    initialIndex: Int,
    mediaRepository: MediaRepository,
    playbackRepository: PlaybackRepository,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var item by remember { mutableStateOf<MediaItem?>(null) }
    var progressMs by remember { mutableLongStateOf(0L) }
    var isPlaying by remember { mutableStateOf(true) }

    LaunchedEffect(chatId, messageId) {
        item = mediaRepository.getMediaDetail(chatId, messageId)
        progressMs = playbackRepository.getResumePosition(messageId)
    }

    val durationMs = (item?.content as? MediaContent.Video)?.durationMs ?: 1L
    val progress = (progressMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    TvScreen(
        title = "视频播放",
        actions = {
            TvPrimaryButton(
                text = "返回",
                onClick = {
                    scope.launch {
                        playbackRepository.saveResumePosition(messageId, progressMs)
                        onBack()
                    }
                },
            )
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
                    text = if (isPlaying) "DEMO VIDEO PLAYING" else "DEMO VIDEO PAUSED",
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
            Text(
                text = item?.caption ?: "视频信息加载中",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge,
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "${progressMs / 1000}s / ${durationMs / 1000}s · ${initialIndex + 1}",
                color = MaterialTheme.colorScheme.secondary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvPrimaryButton(
                    text = "快退",
                    onClick = { progressMs = (progressMs - 10_000L).coerceAtLeast(0L) },
                )
                TvPrimaryButton(
                    text = if (isPlaying) "暂停" else "播放",
                    onClick = { isPlaying = !isPlaying },
                )
                TvPrimaryButton(
                    text = "快进",
                    onClick = { progressMs = (progressMs + 10_000L).coerceAtMost(durationMs) },
                )
            }
        }
    }
}
