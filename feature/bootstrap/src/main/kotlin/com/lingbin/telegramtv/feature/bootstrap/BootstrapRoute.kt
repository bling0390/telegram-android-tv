package com.lingbin.telegramtv.feature.bootstrap

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.lingbin.telegramtv.core.domain.AuthRepository
import kotlinx.coroutines.delay

@Composable
fun BootstrapRoute(
    authRepository: AuthRepository,
    onNavigateHome: () -> Unit,
    onNavigateLogin: () -> Unit,
) {
    LaunchedEffect(authRepository) {
        delay(450L)
        if (authRepository.hasActiveSession()) {
            onNavigateHome()
        } else {
            onNavigateLogin()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text(
            text = "正在检查登录状态",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
