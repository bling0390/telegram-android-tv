package com.lingbin.telegramtv.feature.mediafeed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lingbin.telegramtv.core.designsystem.TvPrimaryButton
import com.lingbin.telegramtv.core.designsystem.TvScreen
import com.lingbin.telegramtv.core.domain.MediaRepository
import com.lingbin.telegramtv.core.model.MediaFilter
import com.lingbin.telegramtv.core.model.MediaItem
import com.lingbin.telegramtv.core.model.MediaType

@Composable
fun MediaFeedRoute(
    chatId: Long,
    title: String,
    mediaRepository: MediaRepository,
    onBack: () -> Unit,
    onOpenImage: (messageId: Long, index: Int) -> Unit,
    onOpenVideo: (messageId: Long, index: Int) -> Unit,
) {
    var filter by remember { mutableStateOf(MediaFilter.All) }
    val items by mediaRepository.observeMedia(chatId, filter).collectAsState(initial = emptyList())

    TvScreen(
        title = title.ifBlank { "媒体" },
        actions = {
            TvPrimaryButton(text = "返回", onClick = onBack)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            FilterRow(
                selected = filter,
                onSelected = { filter = it },
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 190.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                itemsIndexed(items, key = { _, item -> item.messageId }) { index, item ->
                    MediaCard(
                        item = item,
                        onClick = {
                            when (item.type) {
                                MediaType.Image -> onOpenImage(item.messageId, index)
                                MediaType.Video -> onOpenVideo(item.messageId, index)
                                MediaType.Text, MediaType.File -> Unit
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    selected: MediaFilter,
    onSelected: (MediaFilter) -> Unit,
) {
    val filters = listOf(
        MediaFilter.All to "全部",
        MediaFilter.Images to "图片",
        MediaFilter.Videos to "视频",
        MediaFilter.Text to "文字",
        MediaFilter.Files to "文件",
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        filters.forEach { (filter, label) ->
            val color = if (selected == filter) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(color)
                    .clickable { onSelected(filter) }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Text(
                    text = label,
                    color = if (selected == filter) {
                        MaterialTheme.colorScheme.background
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }
    }
}

@Composable
private fun MediaCard(
    item: MediaItem,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .height(180.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
        ) {
            Text(
                text = item.type.name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Text(
            text = item.caption.orEmpty(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
