package com.lingbin.telegramtv.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lingbin.telegramtv.core.domain.AppRepositories
import com.lingbin.telegramtv.feature.auth.QrLoginRoute
import com.lingbin.telegramtv.feature.bootstrap.BootstrapRoute
import com.lingbin.telegramtv.feature.home.HomeRoute
import com.lingbin.telegramtv.feature.imageviewer.ImageViewerRoute
import com.lingbin.telegramtv.feature.mediafeed.MediaFeedRoute
import com.lingbin.telegramtv.feature.settings.SettingsRoute
import com.lingbin.telegramtv.feature.videoplayer.VideoPlayerRoute

@Composable
fun AppNavHost(
    navController: NavHostController,
    repositories: AppRepositories,
    startDestination: String = AppRoutes.Bootstrap,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(AppRoutes.Bootstrap) {
            BootstrapRoute(
                authRepository = repositories.authRepository,
                onNavigateHome = {
                    navController.navigate(AppRoutes.Home) {
                        popUpTo(AppRoutes.Bootstrap) { inclusive = true }
                    }
                },
                onNavigateLogin = {
                    navController.navigate(AppRoutes.QrLogin) {
                        popUpTo(AppRoutes.Bootstrap) { inclusive = true }
                    }
                },
            )
        }

        composable(AppRoutes.QrLogin) {
            QrLoginRoute(
                authRepository = repositories.authRepository,
                onLoggedIn = {
                    navController.navigate(AppRoutes.Home) {
                        popUpTo(AppRoutes.QrLogin) { inclusive = true }
                    }
                    repositories.authRepository.resetDemoSession()
                },
            )
        }

        composable(AppRoutes.Home) {
            HomeRoute(
                chatRepository = repositories.chatRepository,
                onOpenChat = { chatId, title ->
                    navController.navigate(AppDirections.mediaFeed(chatId, title))
                },
                onOpenSettings = {
                    navController.navigate(AppRoutes.Settings)
                },
            )
        }

        composable(
            route = RoutePatterns.MediaFeed,
            arguments = listOf(
                navArgument("chatId") { type = NavType.LongType },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { entry ->
            val chatId = entry.arguments?.getLong("chatId") ?: return@composable
            val title = entry.arguments?.getString("title").orEmpty()
            MediaFeedRoute(
                chatId = chatId,
                title = title,
                mediaRepository = repositories.mediaRepository,
                onBack = navController::popBackStack,
                onOpenImage = { messageId, index ->
                    navController.navigate(AppDirections.imageViewer(chatId, messageId, index))
                },
                onOpenVideo = { messageId, index ->
                    navController.navigate(AppDirections.videoPlayer(chatId, messageId, index))
                },
            )
        }

        composable(
            route = RoutePatterns.ImageViewer,
            arguments = listOf(
                navArgument("chatId") { type = NavType.LongType },
                navArgument("messageId") { type = NavType.LongType },
                navArgument("index") {
                    type = NavType.IntType
                    defaultValue = 0
                },
            ),
        ) { entry ->
            ImageViewerRoute(
                chatId = entry.arguments?.getLong("chatId") ?: return@composable,
                messageId = entry.arguments?.getLong("messageId") ?: return@composable,
                initialIndex = entry.arguments?.getInt("index") ?: 0,
                mediaRepository = repositories.mediaRepository,
                onBack = navController::popBackStack,
            )
        }

        composable(
            route = RoutePatterns.VideoPlayer,
            arguments = listOf(
                navArgument("chatId") { type = NavType.LongType },
                navArgument("messageId") { type = NavType.LongType },
                navArgument("index") {
                    type = NavType.IntType
                    defaultValue = 0
                },
            ),
        ) { entry ->
            VideoPlayerRoute(
                chatId = entry.arguments?.getLong("chatId") ?: return@composable,
                messageId = entry.arguments?.getLong("messageId") ?: return@composable,
                initialIndex = entry.arguments?.getInt("index") ?: 0,
                mediaRepository = repositories.mediaRepository,
                playbackRepository = repositories.playbackRepository,
                onBack = navController::popBackStack,
            )
        }

        composable(AppRoutes.Settings) {
            SettingsRoute(
                authRepository = repositories.authRepository,
                onBack = navController::popBackStack,
                onLoggedOut = {
                    navController.navigate(AppRoutes.QrLogin) {
                        popUpTo(AppRoutes.Home) { inclusive = true }
                    }
                },
            )
        }
    }
}
