# NavGraph 与路由参数草案

## 目标

本文件用于定义 MVP 阶段的页面路由、导航参数、回退策略和 `NavGraph` 组织方式。

目标：

- 固定 MVP 页面路由结构
- 统一导航参数命名
- 避免页面间传递过多对象
- 为 `AppNavHost` 和 `AppRoutes` 提供直接实现依据

## MVP 路由清单

MVP 阶段建议只保留以下页面路由：

- `bootstrap`
- `qr_login`
- `home`
- `media_feed`
- `image_viewer`
- `video_player`
- `settings`

## 路由常量建议

```kotlin
object AppRoutes {
    const val Bootstrap = "bootstrap"
    const val QrLogin = "qr_login"
    const val Home = "home"
    const val MediaFeed = "media_feed"
    const val ImageViewer = "image_viewer"
    const val VideoPlayer = "video_player"
    const val Settings = "settings"
}
```

## 路由参数定义

### 1. `bootstrap`

参数：

- 无

说明：

- 纯启动分流页，不接受外部业务参数

### 2. `qr_login`

参数：

- 无

说明：

- 扫码登录页不需要业务参数

### 3. `home`

参数：

- 无

说明：

- 主页依赖登录态和本地缓存，不依赖外部导航参数

### 4. `media_feed`

参数：

- `chatId: Long`
- `title: String`

说明：

- `chatId` 是核心业务参数
- `title` 用于页面首屏展示，真实标题后续仍可用数据层覆盖

### 5. `image_viewer`

参数：

- `chatId: Long`
- `messageId: Long`
- `index: Int`

说明：

- `chatId + messageId` 用于定位当前媒体
- `index` 用于恢复当前序号与返回焦点

### 6. `video_player`

参数：

- `chatId: Long`
- `messageId: Long`
- `index: Int`

说明：

- 与图片详情页保持一致，便于统一媒体跳转逻辑

### 7. `settings`

参数：

- 无

说明：

- 设置页使用全局数据，不依赖路由入参

## 路由格式建议

推荐字符串格式：

```kotlin
object RoutePatterns {
    const val Bootstrap = "bootstrap"
    const val QrLogin = "qr_login"
    const val Home = "home"
    const val MediaFeed = "media_feed/{chatId}?title={title}"
    const val ImageViewer = "image_viewer/{chatId}/{messageId}?index={index}"
    const val VideoPlayer = "video_player/{chatId}/{messageId}?index={index}"
    const val Settings = "settings"
}
```

## 路由构造函数建议

推荐统一封装路由构造，避免拼字符串散落在页面里。

```kotlin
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
```

## NavGraph 结构建议

MVP 阶段不建议过早拆分复杂子图，但建议保留按功能分组的结构意识。

推荐结构：

```text
root graph
├── bootstrap
├── auth graph
│   └── qr_login
├── main graph
│   ├── home
│   ├── media_feed
│   ├── image_viewer
│   ├── video_player
│   └── settings
```

## Compose Navigation 伪代码

```kotlin
@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = AppRoutes.Bootstrap,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(AppRoutes.Bootstrap) {
            BootstrapRoute()
        }

        composable(AppRoutes.QrLogin) {
            QrLoginRoute()
        }

        composable(AppRoutes.Home) {
            HomeRoute()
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
        ) {
            MediaFeedRoute()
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
        ) {
            ImageViewerRoute()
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
        ) {
            VideoPlayerRoute()
        }

        composable(AppRoutes.Settings) {
            SettingsRoute()
        }
    }
}
```

## 页面跳转约定

### 启动鉴权页

- 会话有效：`navigate(home)`, 并清理 `bootstrap`
- 会话无效：`navigate(qr_login)`, 并清理 `bootstrap`

### 扫码登录页

- 登录成功：`navigate(home)`, 清理登录页返回栈

### 主页

- 进入频道：`navigate(media_feed)`
- 进入设置：`navigate(settings)`

### 频道媒体页

- 图片：`navigate(image_viewer)`
- 视频：`navigate(video_player)`
- 返回：`popBackStack()`

### 设置页

- 普通返回：`popBackStack()`
- 退出登录：`navigate(qr_login)` 并清理主页相关返回栈

## Back Stack 清理建议

### 登录成功后

应清理：

- `bootstrap`
- `qr_login`

避免用户返回到登录页。

### 退出登录后

应清理：

- `home`
- `media_feed`
- `image_viewer`
- `video_player`
- `settings`

避免退出登录后还能返回已登录页面。

## 参数传递约束

推荐规则：

- 只传 ID 和少量首屏展示字段
- 不传完整 `MediaItem`
- 不传完整 `ChatSummary`
- 不在路由中传大文本 caption

理由：

- 避免参数过长
- 避免对象序列化复杂度
- 避免数据源不一致

## SavedState 与恢复建议

页面恢复依赖以下信息：

- `home.focusedIndex`
- `media_feed.filter`
- `media_feed.focusedIndex`
- `media_feed.lastOpenedMessageId`
- `video_player.progress`

这些状态应优先走：

- ViewModel
- `SavedStateHandle`
- 本地缓存

不应全部堆到导航参数里。

## 风险与约束

- `title` 作为路由参数只用于首屏占位，不应视为唯一真实来源
- `index` 可能因列表刷新发生漂移，因此真正恢复仍应以 `messageId` 为准
- 退出登录必须清理返回栈，否则会出现会话越权风险

## 对应文件建议

- `app/src/main/java/.../navigation/AppRoutes.kt`
- `app/src/main/java/.../navigation/AppNavHost.kt`
- `app/src/main/java/.../navigation/Navigator.kt`

## 对应文档

- `docs/MVP页面流程图.md`
- `docs/MVP事件与导航约定.md`
- `docs/ViewModel状态与事件接口草案.md`
