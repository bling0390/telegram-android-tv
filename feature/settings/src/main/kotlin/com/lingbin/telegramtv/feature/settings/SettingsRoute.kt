package com.lingbin.telegramtv.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lingbin.telegramtv.core.designsystem.TvPrimaryButton
import com.lingbin.telegramtv.core.designsystem.TvScreen
import com.lingbin.telegramtv.core.domain.AuthRepository
import kotlinx.coroutines.launch

@Composable
fun SettingsRoute(
    authRepository: AuthRepository,
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    val scope = rememberCoroutineScope()

    TvScreen(
        title = "设置",
        actions = {
            TvPrimaryButton(text = "返回", onClick = onBack)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SettingsItem(
                title = "退出登录",
                subtitle = "清除当前会话并返回扫码登录",
                onClick = {
                    scope.launch {
                        authRepository.logout()
                        onLoggedOut()
                    }
                },
            )
            SettingsItem(
                title = "清理缓存",
                subtitle = "演示工程暂未接入真实缓存",
                onClick = {},
            )
            SettingsItem(
                title = "版本信息",
                subtitle = "0.1.0",
                onClick = {},
            )
        }
    }
}

@Composable
private fun SettingsItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
