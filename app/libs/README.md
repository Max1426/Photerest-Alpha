# Shared AI client 0.2.3

当前 Gradle 引用 photerest-ai-client-0.2.3.aar，匹配源码在同名 sources.zip；旧 AAR 仅作历史副本。需要同签名 AI Hub 0.3.2/code5 或更新版本，不需要为本轮升级中心。

新增 retainRuntime/releaseRuntime 应用前台租约，与搜索范围 owner 共用同一中心连接和保活；应用租约不扫描或核对图库。AAR 不含模型与原生推理库，模型和共享数据保持原有契约。详见根目录 QUICK-RESULTS-FOREGROUND-FIX-2026-11-28.md。
