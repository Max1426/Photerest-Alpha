# Alpha 1.11.5 · 移除长按快捷搜索

## 本轮结果

仅修改 Alpha，版本 1.11.5 / versionCode 35；applicationId 继续为 com.photerest.app.material。SDK 保持 0.2.3，AI Hub 保持 0.3.2。经典版、中心、独立实验应用及联网后端均未修改。

中间搜索按钮恢复为标准 Material NavigationBarItem 的点击路径：点击进入完整本地搜索，φ 未开启时显示原有启用提示。保留点击反馈和按钮回弹，长按不再唤出快捷搜索、彩虹边缘光、叮声或专用震动。

## 删除的实现

- 移除 QuickSearch.kt 与 QuickWindow.kt，包括快捷控制器、独立结果层、按键长按处理、系统栏切换和全窗口光效。
- 移除应用根部的快捷背景采样、IME 锁、快捷相册范围发布及订阅；不再初始化快捷控制器的音效、震动和独立索引包装对象。
- 移除 φ 设置中的长按触感选项，删除仅用于长按的 FlowHaptics 与 HapticChoice。
- 清理 PhotoListOrigin.Quick 和照片/视频来源分支。普通相册、收藏及完整搜索的照片展开、预测返回仍使用原有 PhotoMotion。
- 老的长按偏好键不再读取或展示，不清理用户偏好文件，也不迁移模型、照片或索引。

## 保留的基础功能

φ 总开关、本地语义搜索、相册选择与分析、匹配百分比、共享模型与向量库、模型管理、完整搜索界面及其状态提示均保留。

Google 联网搜图及其授权、上传确认、共享额度、历史结果复用、搜索按钮毛玻璃设置保留。Alpha 本地搜图与 Google 操作指南保留；指南共享使用的绘制、玻璃、照片和音效资源不盲目删除。

ForegroundAiRuntime 不变：φ 开启且应用在前台时，各页面之间持续保活；退后台或锁屏释放前台租约。SDK、AIDL、中心通知和模型原始解码/预处理/推理算法均不变。

## 构建与交付

JDK：C:\Program Files\Microsoft\jdk-21.0.12.101-hotspot；Android SDK 35；JVM 17。

命令：`./gradlew.bat :app:assembleDebug -PimageSearchOrigin=https://photerest-image-search.songy9539.workers.dev --offline --console=plain`

交付：`artifacts/v1.11.5/Photerest-Alpha-1.11.5.apk`。保留应用 ID 和签名配置，可直接覆盖安装，不卸载、不清数据。无需更新经典版、AI Hub 或实验软件。

本轮只构建与安装包静态检查，未运行单元测试、Lint、模拟器、手机测试或模型推理；未自动安装、未发布 GitHub 或网站。运行表现交由用户验收。

源码修改前快照在 `artifacts/remove-long-press-search/source-before-fix.zip`。版本目录提供构建日志、元数据、SHA256SUMS.txt、本说明和便于独立接手的源码快照，所有交付均在 Alpha 工程内部。

## 待用户验收

- 点击中间搜索按钮仍可进入完整搜索；φ 关闭时正常引导开启。
- 长按中间按钮无快捷框、彩虹光效、叮声或专用长震动；普通点击震动和按压回弹正常。
- φ 设置无长按触感项，本地搜图、Google 设置及两种指南入口保留。
- 普通搜索结果、匹配百分比、图片展开及预测返回正常；已有模型与共享结果继续复用。
- φ 开启时切换主页、搜索、个人和设置，中心通知不因页面切换消失；离开应用后按原有规则释放。

轻量化主要是取消运行时快捷控制器、采样和额外窗口绘制，APK 仍保留基础功能及教程共用资源，不能把体积变化当作已测出的内存或帧率收益。
