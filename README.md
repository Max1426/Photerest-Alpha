# Photerest Alpha

> **最新本地构建 1.11.5 / code35**：移除长按中间按钮的快捷搜索与专用光效/触感，保留完整搜索及基础 φ 智能，前台保活不变。仅构建、未安装或运行验收；继续使用 SDK0.2.3 / AI Hub0.3.2。详见 [ALPHA-SIMPLIFY-1.11.5.md](ALPHA-SIMPLIFY-1.11.5.md)。以下为历史记录。

> **最新本地构建 1.11.4 / code34**：快捷结果区扩大、预测返回与光效连续化、整个应用前台期间保活。内置 SDK 0.2.3，继续使用 AI Hub 0.3.2，无需升级中心。仅构建、未安装或运行验收。详见 [QUICK-RESULTS-FOREGROUND-FIX-2026-11-28.md](QUICK-RESULTS-FOREGROUND-FIX-2026-11-28.md)。以下为历史记录。

> **最新本地构建 1.11.3 / code33**：模型中心连接恢复与使用期间前台通知。需要先覆盖安装 AI Hub 0.3.2，再更新客户端；仅构建，手机验收由用户完成。详见 [HUB-CONNECTION-FIX-2026-11-28.md](HUB-CONNECTION-FIX-2026-11-28.md)。以下旧版本说明均为历史记录。

> **最新本地构建 1.11.2 / code32**：全屏光效与快捷键盘过渡修复，只完成构建、待用户验收。详见 [QUICK-WINDOW-FIX-2026-11-28.md](QUICK-WINDOW-FIX-2026-11-28.md)。AI中心仍为0.3.1，不用更新。

> **本地搜索修复更新（2026-11-28）**：经典2.6.1 / Alpha1.11.1 / 中心0.3.1，SDK0.2.1。只完成构建、待用户手机验收；最新入口：[SEARCH-PERFORMANCE-FIX-2026-11-28.md](SEARCH-PERFORMANCE-FIX-2026-11-28.md)。下方旧版本/性能实现以新说明为准。

> **本地开发版本 1.11.0 / code30（2026-11-28）**：操作引导、长按快捷搜索和 AI Hub 0.3.0 共享分析库已写入并构建。先安装同签名中心 0.3.0，再覆盖安装客户端。仅构建、未做运行验证。请先读 [SHARED-AI-GUIDE-HANDOFF-2026-11-28.md](SHARED-AI-GUIDE-HANDOFF-2026-11-28.md)。下方旧版本与公开下载内容为历史记录，本轮没有发布 GitHub。

> 本地开发版本 **1.10.1（29）** 修复 φ 智能抽屉过渡：抽屉在现有窗口内显示，统一进出场与拖动，保留后方底栏位置。沿用 1.10.0 的默认关闭、模型复用和 Google 授权规则。安装包与验证记录在 `artifacts/v1.10.1`，尚未发布 GitHub；下方公开下载仍为既有发布记录。

基于 Kotlin、Jetpack Compose 和 Material 3 的开源 Android 照片与视频浏览应用。支持收藏、每日精选、无字模式、原位过渡，以及独立的本地 AI 搜索实验和 Google 联网搜图。

## 最新版本：1.8.2

[下载 Alpha APK](https://github.com/Max1426/Photerest-Alpha/releases/download/v1.8.2/Photerest-Alpha-1.8.2.apk) · [Release](https://github.com/Max1426/Photerest-Alpha/releases/tag/v1.8.2) · [校验值](https://github.com/Max1426/Photerest-Alpha/releases/download/v1.8.2/SHA256SUMS.txt) · [验证记录](docs/verification-1.8.2.md)

- 修复不同视频的封面串位，保留视频展开、缩回、预测返回和进度延续。
- Google 联网搜图在每次新搜索前确认上传与一次共享额度消耗；历史结果保存在本机，重复查看免费。结果面板的拖动和首次加载已修复。
- 照片详情搜索按钮默认使用 Material 取色毛玻璃，可关闭或调节 0–30 dp（默认 14 dp）。Android 12 以下使用实色 Material 按钮。新加入的搜图界面采用 Material 3 Expressive。
- 主页、关联相册与收藏支持照片和视频混排、静音预览、分享和打开原图/视频。无字模式默认开启。

应用 ID `com.photerest.app.material`；最低 Android 8.0；可与[经典版](https://github.com/Max1426/Photerest)并排安装。覆盖升级需要签名一致。

## 本地 AI 搜索实验与模型中心

本地 AI 需要 **Android 12+ ARM64**；从 1.7.2 起必须先安装同签名的 [Photerest AI Hub 0.1.0](https://github.com/Max1426/Photerest-Alpha/releases/download/v1.8.2/Photerest-AI-Hub-0.1.0.apk)。模型约 485 MB，**未包含在 APK 中**。中心准备模型后，本地索引与查询在手机运行。共享中心、迁移与跨应用推理仅构建完成，仍待手机验收；不要将其视为已经验证稳定的生产功能。经典版尚未接入中心。

[模型中心源码（Apache-2.0）](https://github.com/Max1426/Photerest-Alpha/releases/download/v1.8.2/Photerest-AI-Hub-0.1.0-source.zip) · [安装与迁移说明](docs/AI-HUB-SETUP.md)。客户端 AAR 及对应源码在 `app/libs`，Alpha 构建不依赖桌面其他目录。模型另有自身许可，参见模型中心 NOTICE。

Google 联网搜图与本地 AI 独立：联网搜图经确认后上传缩放副本，并与经典版共用服务端额度，不是离线 AI，也不等同于 Google Lens 网页。

## 构建

JDK 17+、Android SDK 35。配置本机 SDK 路径后：

```powershell
.\gradlew.bat :app:assembleDebug -PimageSearchOrigin=https://photerest-image-search.songy9539.workers.dev
```

不传 `imageSearchOrigin` 时，联网识图服务未配置；本地浏览不受影响。输出在 `app/build/outputs/apk/debug/`。自行构建默认使用本机调试证书，可能无法覆盖官方发布包或连接官方 Hub；自行编译中心与客户端时应使用同一签名。

## 文档与许可

[更新记录](CHANGELOG.md) · [博客更新交接](docs/BLOG-HANDOFF-2026-11-22.md) · [Apache-2.0](LICENSE) · [第三方声明](NOTICE)。Google 标志归 Google LLC 所有，模型许可与客户端源码许可独立。测试资源为生成的几何图片与视频；模拟器验证不代表真机验收。
