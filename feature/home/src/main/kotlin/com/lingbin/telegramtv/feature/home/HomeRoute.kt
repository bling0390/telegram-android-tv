package com.lingbin.telegramtv.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lingbin.telegramtv.core.designsystem.TvPrimaryButton
import com.lingbin.telegramtv.core.designsystem.TvScreen
import com.lingbin.telegramtv.core.domain.ChatRepository
import com.lingbin.telegramtv.core.model.ChatSummary

@Composable
fun HomeRoute(
    chatRepository: ChatRepository,
    onOpenChat: (chatId: Long, title: String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val chats by chatRepository.observeChats().collectAsState(initial = emptyList())

    TvScreen(
        title = "频道与群组",
        actions = {
            TvPrimaryButton(text = "设置", onClick = onOpenSettings)
        },
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 220.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            items(chats, key = { it.chatId }) { chat ->
                ChatCard(
                    chat = chat,
                    onClick = { onOpenChat(chat.chatId, chat.title) },
                )
            }
        }
    }
}

@Composable
private fun ChatCard(
    chat: ChatSummary,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(18.dp)
            .height(150.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = chat.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${chat.type.name} · 未读 ${chat.unreadCount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
