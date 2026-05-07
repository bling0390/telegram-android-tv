# MVP 事件与导航约定

## 目标

本文件用于统一 MVP 阶段的页面事件命名、导航触发方式、返回规则和一次性副作用处理方式。

目的：

- 降低各页面交互实现的不一致
- 避免页面之间重复定义导航规则
- 让 ViewModel 和 UI 的职责边界更清晰

## 设计原则

- 页面状态通过 `UiState` 表达
- 用户动作通过 `UiEvent` 输入
- 一次性动作通过 `UiEffect` 输出
- 导航不直接写在 Composable 内部业务逻辑中
- 返回路径必须固定、可预测

## 推荐模式

每个页面建议统一采用以下结构：

```kotlin
interface UiEvent
interface UiEffect

data class UiState(...)

class XxxViewModel : ViewModel() {
    val uiState: StateFlow<UiState>
    val uiEffect: Flow<UiEffect>

    fun onEvent(event: UiEvent)
}
```

## 导航总原则

### 1. 导航只能由 ViewModel 发出意图

Composable 不直接持有复杂路由判断。

推荐方式：

- ViewModel 发出 `UiEffect.NavigateTo...`
- 页面层收集 effect 后调用 navigator

### 2. 返回路径必须稳定

固定返回规则：

- 图片详情页 -> 频道媒体页
- 视频播放页 -> 频道媒体页
- 频道媒体页 -> 主页
- 设置页 -> 主页
- 扫码登录成功 -> 主页
- 退出登录 -> 扫码登录页

### 3. 启动分流不在普通页面做

启动鉴权页负责：

- 去主页
- 去扫码登录页

扫码登录页和主页都不再负责首页分流。

## 事件命名约定

推荐命名格式：

- `OnScreenStarted`
- `OnRetryClicked`
- `OnBackPressed`
- `OnItemFocused`
- `OnItemClicked`
- `OnFilterSelected`
- `OnRefreshClicked`

命名规则：

- 用户主动行为使用 `On...`
- 异步回调不要直接暴露给 UI 层

## Effect 命名约定

推荐命名格式：

- `NavigateToHome`
- `NavigateToQrLogin`
- `NavigateToMediaFeed`
- `NavigateToImageViewer`
- `NavigateToVideoPlayer`
- `NavigateToSettings`
- `ShowToast`
- `ShowDialog`

规则：

- effect 只表示一次性行为
- 不要把可持久状态放进 effect

## 页面导航清单

### 启动鉴权页

允许发出的 effect：

- `NavigateToHome`
- `NavigateToQrLogin`

### 扫码登录页

允许发出的 effect：

- `NavigateToHome`
- `ShowToast`

### 主页

允许发出的 effect：

- `NavigateToMediaFeed(chatId, title)`
- `NavigateToSettings`

### 频道媒体页

允许发出的 effect：

- `NavigateBack`
- `NavigateToImageViewer(chatId, messageId, index)`
- `NavigateToVideoPlayer(chatId, messageId, index)`
- `ShowToast`

### 图片详情页

允许发出的 effect：

- `NavigateBack`
- `ShowToast`

### 视频播放页

允许发出的 effect：

- `NavigateBack`
- `ShowToast`

### 设置页

允许发出的 effect：

- `NavigateBack`
- `NavigateToQrLogin`
- `ShowToast`
- `ShowDialog`

## 返回键处理约定

### 启动鉴权页

- 第一阶段不处理返回键

### 扫码登录页

- 未登录时不返回主页
- 返回键可交由系统处理，或在产品层决定是否退出应用

### 主页

- 返回键退出应用或回系统

### 频道媒体页

- 返回主页

### 图片详情页

- 返回频道媒体页

### 视频播放页

- 若控制层打开，先收起控制层
- 否则返回频道媒体页

### 设置页

- 返回主页

## 焦点事件约定

TV 页面需要明确处理焦点变化，但焦点不应直接触发导航。

推荐事件：

```kotlin
data class OnItemFocused(val index: Int) : HomeUiEvent
data class OnMediaFocused(val index: Int) : MediaFeedUiEvent
```

用途：

- 保存当前位置
- 触发轻量预取
- 恢复返回时焦点

不建议用途：

- 焦点一移动就自动跳转

## 重试与刷新约定

### 重试

用于错误态恢复。

### 刷新

用于当前内容重新拉取。

扫码登录页例外：

- 第一阶段只保留一个用户动作 `刷新二维码`
- 不再区分刷新和重试按钮

## 一次性弹窗约定

需要确认的动作统一走 effect：

- 退出登录确认
- 清理缓存确认

推荐方式：

```kotlin
sealed interface SettingsUiEffect {
    data object ShowLogoutConfirmDialog : SettingsUiEffect
    data object ShowClearCacheConfirmDialog : SettingsUiEffect
}
```

## 导航参数约定

### 主页 -> 频道媒体页

- `chatId`
- `title`

### 频道媒体页 -> 图片详情页

- `chatId`
- `messageId`
- `index`

### 频道媒体页 -> 视频播放页

- `chatId`
- `messageId`
- `index`

不要在导航参数中直接传完整对象，避免页面间状态不一致。

## 页面恢复约定

从详情页返回时：

- 频道媒体页尽量恢复到原焦点项
- 主页返回时尽量恢复到原频道卡片

恢复依赖：

- `focusedIndex`
- `lastSelectedFilter`
- `lastOpenedMessageId`

## 实施建议

MVP 阶段先统一以下三点：

1. 所有页面都走 `State + Event + Effect`
2. 导航统一通过 effect 输出
3. 返回路径不做动态歧义分支

## 对应文档

- `docs/MVP页面流程图.md`
- `docs/MVP页面状态流转图.md`
- `docs/扫码登录设计.md`
- `docs/启动鉴权页设计.md`
- `docs/主页设计.md`
- `docs/频道媒体页设计.md`
- `docs/图片详情页设计.md`
- `docs/视频播放页设计.md`
- `docs/设置页设计.md`
