# MVP 页面状态流转图

## 目标

本文件用于汇总 MVP 阶段各页面内部状态的流转关系，作为页面流程图的补充。

页面流程图解决的是：

- 页面之间怎么跳转

本文件解决的是：

- 单个页面内部从 `Loading` 到 `Content / Empty / Error / Success` 的状态变化

## 适用页面

- 启动鉴权页
- 扫码登录页
- 主页
- 频道媒体页
- 图片详情页
- 视频播放页
- 设置页

## 状态流转图

```mermaid
flowchart TD
  A["App 启动"] --> B["启动鉴权 Checking"]
  B -->|"会话有效"| C["主页 Loading"]
  B -->|"会话无效"| D["扫码登录 Requesting"]
  B -->|"检查失败"| E["启动鉴权 Error"]
  E -->|"重新检查"| B

  D -->|"二维码生成成功"| F["扫码登录 QrReady"]
  D -->|"生成失败"| G["扫码登录 Failed"]
  F -->|"二维码过期/刷新"| D
  F -->|"授权成功"| C
  G -->|"刷新二维码"| D

  C -->|"列表加载成功"| H["主页 Content"]
  C -->|"无数据"| I["主页 Empty"]
  C -->|"加载失败"| J["主页 Error"]
  I -->|"刷新"| C
  J -->|"重新加载"| C

  H -->|"进入频道"| K["频道媒体页 Loading"]
  K -->|"加载成功"| L["频道媒体页 Content"]
  K -->|"无数据"| M["频道媒体页 Empty"]
  K -->|"加载失败"| N["频道媒体页 Error"]
  M -->|"切换筛选/刷新"| K
  N -->|"重新加载"| K

  L -->|"打开图片"| O["图片详情页 Loading"]
  L -->|"打开视频"| P["视频播放页 Loading"]

  O -->|"图片加载成功"| Q["图片详情页 Content"]
  O -->|"加载失败"| R["图片详情页 Error"]
  R -->|"重新加载"| O

  P -->|"资源就绪"| S["视频播放页 Playing"]
  P -->|"播放失败"| T["视频播放页 Error"]
  T -->|"重新加载"| P

  H -->|"进入设置"| U["设置页 Content"]
  U -->|"执行操作中"| V["设置页 Processing"]
  V -->|"成功"| U
  V -->|"失败"| W["设置页 Error"]
  W -->|"重试/返回"| U
```

## 各页面状态说明

### 1. 启动鉴权页

状态：

- `Checking`
- `Error`

规则：

- 启动鉴权页不需要 `Content`
- 成功时直接跳转，不停留在页面上

### 2. 扫码登录页

状态：

- `Requesting`
- `QrReady`
- `Authorizing`
- `Failed`
- `Success`

规则：

- 二维码过期时，自动回到 `Requesting`
- 页面只保留一个用户恢复动作：`刷新二维码`

### 3. 主页

状态：

- `Loading`
- `Content`
- `Empty`
- `Error`

规则：

- 若聊天列表为空，允许进入 `Empty`
- `Empty` 和 `Error` 都可以重新触发加载

### 4. 频道媒体页

状态：

- `Loading`
- `Content`
- `Empty`
- `Error`

规则：

- 不同筛选条件下允许出现 `Empty`
- 切换筛选项时回到 `Loading`
- 分页失败时可按实现细化为局部错误或整体错误，MVP 先按整体错误处理

### 5. 图片详情页

状态：

- `Loading`
- `Content`
- `Error`

规则：

- 图片详情页不需要 `Empty`
- 当前图片不存在或加载失败时统一进入 `Error`

### 6. 视频播放页

状态：

- `Loading`
- `Playing`
- `Error`

规则：

- 视频资源准备完成后进入 `Playing`
- 暂停和继续属于 `Playing` 内部子状态，不单独拆页面级状态

### 7. 设置页

状态：

- `Content`
- `Processing`
- `Error`

规则：

- 设置页第一阶段不需要 `Loading` 和 `Empty`
- 执行 `退出登录` 或 `清理缓存` 时进入 `Processing`

## 统一状态设计约定

### 哪些页面允许 `Empty`

允许：

- 主页
- 频道媒体页

不允许：

- 启动鉴权页
- 扫码登录页
- 图片详情页
- 视频播放页
- 设置页

### 哪些页面允许 `Processing`

允许：

- 设置页

可选：

- 扫码登录页中的 `Authorizing` 可以视为一种特殊 processing

### 哪些页面应该快速跳转，不停留在成功页

- 启动鉴权页
- 扫码登录页

这两个页面成功后都应该直接路由到下一页，而不是再显示额外成功页。

## 状态驱动建议

推荐所有页面都采用：

- 单一 `UiState`
- 单一事件入口
- ViewModel 负责状态转换
- Composable 仅做状态渲染

## MVP 阶段建议

第一阶段优先保证以下状态切换稳定：

1. `Loading -> Content`
2. `Loading -> Error`
3. `Content -> Error` 后可恢复
4. `QrReady -> Requesting -> QrReady`
5. `Playing -> Error -> Loading -> Playing`

不要在第一阶段就把状态拆得过细，否则实现复杂度会显著上升。

## 对应文档

- `docs/MVP页面流程图.md`
- `docs/扫码登录设计.md`
- `docs/启动鉴权页设计.md`
- `docs/主页设计.md`
- `docs/频道媒体页设计.md`
- `docs/图片详情页设计.md`
- `docs/视频播放页设计.md`
- `docs/设置页设计.md`
