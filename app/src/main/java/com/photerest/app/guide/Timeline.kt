package com.photerest.app.guide
import com.photerest.app.R

internal enum class GuideTrack(val title: String, val shortTitle: String) {
    LOCAL("用文字，找到你的照片", "Alpha · 本地搜图"),
    CLASSIC("经典版，让记忆回到眼前", "经典版 · 本地搜图"),
    GOOGLE("从一张照片，发现更多", "Alpha · Google 搜图")
}

internal data class Chapter(val key: String, val label: String, val caption: String, val detail: String, val duration: Int)

internal fun chapters(track: GuideTrack): List<Chapter> = when (track) {
    GuideTrack.LOCAL -> listOf(
        Chapter("enable", "开启 φ", "先在设置里启用 φ 智能", "个人页 → 设置 → φ 智能，打开总开关。", 9),
        Chapter("prepare", "准备模型", "准备一次，之后复用", "进入本地 AI，选择组件安装包；完成系统安装后，在中心准备模型。过程已缩短。", 12),
        Chapter("entry", "进入搜索", "点底部的「搜索」", "回到 Alpha，打开 φ 智能搜索。", 6),
        Chapter("album", "选择相册", "先选照片，再分析", "点「更换」选择相册，然后点「分析 6 张照片」。首次分析需要等待，过程已缩短。", 11),
        Chapter("query", "输入描述", "像描述一段记忆一样搜索", "分析完成后，输入「海边」；停顿片刻，结果会自动更新。", 10),
        Chapter("result", "查看照片", "找到后，点开看大图", "照片从结果卡片展开，返回时回到原来的位置。", 12)
    )
    GuideTrack.CLASSIC -> listOf(
        Chapter("classic-enable", "开启智能", "从经典版的设置开始", "个人页 → 设置 → φ 智能，打开总开关。", 9),
        Chapter("classic-prepare", "准备模型", "模型准备一次，两个应用共用", "本地 AI → 选择本地 APK → 系统确认 → 打开模型中心。已有模型可以直接复用；准备过程已缩短。", 12),
        Chapter("classic-entry", "普通搜索", "轻点中间花环，进入完整搜索", "底部三枚独立按钮依次是主页、搜索和个人。普通点击有系统轻点反馈。", 6),
        Chapter("classic-album", "选择与分析", "选择范围，分析一次", "选择「旅行与日常」，点「分析 6 张照片」。只搜索已授权、已分析的照片；进度为缩短演示。", 11),
        Chapter("classic-query", "输入描述", "用几个词，找回一段记忆", "输入「海边」，停顿片刻自动显示结果。经典版保留自己的列表与黑白界面。", 10),
        Chapter("classic-shortcut", "相册内长按", "按住半秒，叮声后快速汇流", "实验功能：回到「旅行与日常」，按住中间花环按钮约 550ms；光流约 220ms 汇聚顶部，松手也会继续打开快捷搜索。教程仅播放叮声，不震动。", 12),
        Chapter("classic-result", "查看结果", "照片从原卡片展开，再回到原位", "快捷搜索输入「海边」并点击结果。展开约 360ms、缩回约 300ms，背后的照片始终保留。", 10),
        Chapter("classic-exit", "返回与退出", "关掉搜索，继续浏览原相册", "保留描述与结果；先收键盘，再关闭快捷框，回到原相册和原来的浏览位置。", 10)
    )
    GuideTrack.GOOGLE -> listOf(
        Chapter("extension", "开启扩展", "开启已获授权的 Google 扩展", "先开启 φ 智能。联网扩展仍为 Beta，仅已授权设备可用。", 9),
        Chapter("photo", "打开照片", "在照片详情，点搜图按钮", "右下角的放大镜是 Google 搜图入口。", 8),
        Chapter("consent", "确认上传", "先确认，再使用一次额度", "阅读上传说明，再点「允许搜图（消耗 1 次）」。这段操作演示不会真的上传。", 10),
        Chapter("online", "浏览结果", "上拉面板，发现相关图片", "等待结果后上拉浏览，再点击卡片查看图片来源。加载过程已缩短。", 10),
        Chapter("history", "免费回看", "同一张照片，历史直接看", "再次打开搜图面板，已保存的结果无需再次上传，也不消耗额度。", 8)
    )
}

internal data class TimelineFrame(val index: Int, val local: Float, val chapter: Chapter)
internal fun totalSeconds(track: GuideTrack) = chapters(track).sumOf { it.duration }.toFloat()
internal fun frameAt(track: GuideTrack, seconds: Float): TimelineFrame {
    val all = chapters(track)
    var remaining = seconds.coerceIn(0f, totalSeconds(track))
    all.forEachIndexed { i, chapter ->
        if (remaining < chapter.duration || i == all.lastIndex) {
            return TimelineFrame(i, (remaining / chapter.duration).coerceIn(0f, 1f), chapter)
        }
        remaining -= chapter.duration
    }
    error("Empty tutorial")
}
internal fun chapterStart(track: GuideTrack, index: Int): Float = chapters(track).take(index.coerceIn(0, chapters(track).lastIndex)).sumOf { it.duration }.toFloat()
internal fun advance(track: GuideTrack, seconds: Float, delta: Float) = (seconds + delta.coerceAtLeast(0f)).coerceIn(0f, totalSeconds(track))

// Shared with the scene: the only audible event is normal playback crossing this point.
internal const val CLASSIC_HOLD_START_SECONDS=2f
internal val classicCueSeconds: Float get() = chapterStart(GuideTrack.CLASSIC,5)+CLASSIC_HOLD_START_SECONDS+HOLD_MILLIS/1000f
