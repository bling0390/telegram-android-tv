# ViewModel 状态与事件接口草案

## 目标

本文件定义 MVP 阶段各核心页面的 ViewModel 接口草案，包括：

- `UiState`
- `UiEvent`
- `UiEffect`

目标不是直接作为最终代码，而是作为统一实现边界。

## 通用约定

每个页面建议采用以下结构：

```kotlin
interface XxxUiEvent
interface XxxUiEffect
data class XxxUiState(...)

class XxxViewModel : ViewModel() {
    val uiState: StateFlow<XxxUiState>
    val uiEffect: Flow<XxxUiEffect>
    fun onEvent(event: XxxUiEvent)
}
```

## 1. 启动鉴权页

```kotlin
sealed interface BootstrapUiState {
    data object Checking : BootstrapUiState
    data class Error(
        val message: String,
        val retryable: Boolean,
    ) : BootstrapUiState
}

sealed interface BootstrapUiEvent {
    data object OnScreenStarted : BootstrapUiEvent
    data object OnRetryClicked : BootstrapUiEvent
}

sealed interface BootstrapUiEffect {
    data object NavigateToHome : BootstrapUiEffect
    data object NavigateToQrLogin : BootstrapUiEffect
}
```

## 2. 扫码登录页

```kotlin
data class QrLoginUiState(
    val screenState: QrLoginScreenState,
    val qrContent: String? = null,
    val message: String? = null,
)

enum class QrLoginScreenState {
    Requesting,
    QrReady,
    Authorizing,
    Failed,
}

sealed interface QrLoginUiEvent {
    data object OnScreenStarted : QrLoginUiEvent
    data object OnRefreshClicked : QrLoginUiEvent
}

sealed interface QrLoginUiEffect {
    data object NavigateToHome : QrLoginUiEffect
    data class ShowToast(val message: String) : QrLoginUiEffect
}
```

## 3. 主页

```kotlin
data class HomeUiState(
    val screenState: HomeScreenState,
    val items: List<ChatCardUiModel> = emptyList(),
    val focusedIndex: Int = 0,
    val message: String? = null,
)

enum class HomeScreenState {
    Loading,
    Content,
    Empty,
    Error,
}

sealed interface HomeUiEvent {
    data object OnScreenStarted : HomeUiEvent
    data object OnRetryClicked : HomeUiEvent
    data class OnItemFocused(val index: Int) : HomeUiEvent
    data class OnItemClicked(
        val chatId: Long,
        val title: String,
    ) : HomeUiEvent
    data object OnSettingsClicked : HomeUiEvent
    data object OnBackPressed : HomeUiEvent
}

sealed interface HomeUiEffect {
    data class NavigateToMediaFeed(
        val chatId: Long,
        val title: String,
    ) : HomeUiEffect
    data object NavigateToSettings : HomeUiEffect
    data object ExitApp : HomeUiEffect
}
```

## 4. 频道媒体页

```kotlin
data class MediaFeedUiState(
    val screenState: MediaFeedScreenState,
    val title: String = "",
    val filter: MediaFilter = MediaFilter.All,
    val items: List<MediaCardUiModel> = emptyList(),
    val focusedIndex: Int = 0,
    val message: String? = null,
)

enum class MediaFeedScreenState {
    Loading,
    Content,
    Empty,
    Error,
}

sealed interface MediaFeedUiEvent {
    data object OnScreenStarted : MediaFeedUiEvent
    data object OnRetryClicked : MediaFeedUiEvent
    data object OnBackPressed : MediaFeedUiEvent
    data class OnFilterSelected(val filter: MediaFilter) : MediaFeedUiEvent
    data class OnMediaFocused(val index: Int) : MediaFeedUiEvent
    data class OnMediaClicked(
        val messageId: Long,
        val type: MediaType,
        val index: Int,
    ) : MediaFeedUiEvent
}

sealed interface MediaFeedUiEffect {
    data object NavigateBack : MediaFeedUiEffect
    data class NavigateToImageViewer(
        val chatId: Long,
        val messageId: Long,
        val index: Int,
    ) : MediaFeedUiEffect
    data class NavigateToVideoPlayer(
        val chatId: Long,
        val messageId: Long,
        val index: Int,
    ) : MediaFeedUiEffect
    data class ShowToast(val message: String) : MediaFeedUiEffect
}
```

## 5. 图片详情页

```kotlin
data class ImageViewerUiState(
    val screenState: ImageViewerScreenState,
    val imageUrl: String? = null,
    val caption: String? = null,
    val senderName: String? = null,
    val timestampText: String? = null,
    val indexText: String? = null,
    val infoVisible: Boolean = true,
    val isLongImage: Boolean = false,
    val message: String? = null,
)

enum class ImageViewerScreenState {
    Loading,
    Content,
    Error,
}

sealed interface ImageViewerUiEvent {
    data object OnScreenStarted : ImageViewerUiEvent
    data object OnRetryClicked : ImageViewerUiEvent
    data object OnBackPressed : ImageViewerUiEvent
    data object OnPreviousClicked : ImageViewerUiEvent
    data object OnNextClicked : ImageViewerUiEvent
    data object OnToggleInfoClicked : ImageViewerUiEvent
    data object OnScrollUpPressed : ImageViewerUiEvent
    data object OnScrollDownPressed : ImageViewerUiEvent
}

sealed interface ImageViewerUiEffect {
    data object NavigateBack : ImageViewerUiEffect
    data class ShowToast(val message: String) : ImageViewerUiEffect
}
```

## 6. 视频播放页

```kotlin
data class VideoPlayerUiState(
    val screenState: VideoPlayerScreenState,
    val title: String? = null,
    val progressMs: Long = 0L,
    val durationMs: Long = 0L,
    val overlayVisible: Boolean = true,
    val isPlaying: Boolean = false,
    val indexText: String? = null,
    val message: String? = null,
)

enum class VideoPlayerScreenState {
    Loading,
    Playing,
    Error,
}

sealed interface VideoPlayerUiEvent {
    data object OnScreenStarted : VideoPlayerUiEvent
    data object OnRetryClicked : VideoPlayerUiEvent
    data object OnBackPressed : VideoPlayerUiEvent
    data object OnPlayPauseClicked : VideoPlayerUiEvent
    data object OnSeekForwardClicked : VideoPlayerUiEvent
    data object OnSeekBackwardClicked : VideoPlayerUiEvent
    data object OnShowOverlay : VideoPlayerUiEvent
    data object OnHideOverlay : VideoPlayerUiEvent
}

sealed interface VideoPlayerUiEffect {
    data object NavigateBack : VideoPlayerUiEffect
    data class ShowToast(val message: String) : VideoPlayerUiEffect
}
```

## 7. 设置页

```kotlin
data class SettingsUiState(
    val screenState: SettingsScreenState,
    val items: List<SettingsItemUiModel> = emptyList(),
    val focusedIndex: Int = 0,
    val processingAction: SettingsAction? = null,
    val message: String? = null,
)

enum class SettingsScreenState {
    Content,
    Processing,
    Error,
}

sealed interface SettingsUiEvent {
    data object OnScreenStarted : SettingsUiEvent
    data object OnBackPressed : SettingsUiEvent
    data class OnItemFocused(val index: Int) : SettingsUiEvent
    data class OnItemClicked(val action: SettingsAction) : SettingsUiEvent
    data object OnLogoutConfirmed : SettingsUiEvent
    data object OnClearCacheConfirmed : SettingsUiEvent
    data object OnDialogDismissed : SettingsUiEvent
    data object OnRetryClicked : SettingsUiEvent
}

sealed interface SettingsUiEffect {
    data object NavigateBack : SettingsUiEffect
    data object NavigateToQrLogin : SettingsUiEffect
    data object ShowLogoutConfirmDialog : SettingsUiEffect
    data object ShowClearCacheConfirmDialog : SettingsUiEffect
    data class ShowToast(val message: String) : SettingsUiEffect
}
```

## 实施建议

第一阶段落地时，建议优先保证：

- `UiState` 能完整表达页面结构
- `UiEvent` 只包含页面真实需要的用户动作
- `UiEffect` 只保留一次性导航和弹窗行为

不要在第一阶段把所有内部实现细节都暴露到 `UiEvent`。

## 与文档关系

本文件和以下文档配套使用：

- `docs/MVP事件与导航约定.md`
- `docs/MVP页面流程图.md`
- `docs/MVP页面状态流转图.md`
- 各页面设计文档
