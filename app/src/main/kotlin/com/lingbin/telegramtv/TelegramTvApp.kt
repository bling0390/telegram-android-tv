package com.lingbin.telegramtv

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import com.lingbin.telegramtv.core.designsystem.TelegramTvTheme
import com.lingbin.telegramtv.data.fake.FakeRepositoriesFactory
import com.lingbin.telegramtv.navigation.AppNavHost

@Composable
fun TelegramTvApp() {
    val repositories = remember { FakeRepositoriesFactory.create() }
    val navController = rememberNavController()

    TelegramTvTheme {
        AppNavHost(
            navController = navController,
            repositories = repositories,
        )
    }
}
