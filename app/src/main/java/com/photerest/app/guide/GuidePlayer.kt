package com.photerest.app.guide
import com.photerest.app.R
import android.animation.ValueAnimator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.BitmapFactory
import kotlin.math.roundToInt


internal fun android.content.Context.guideActivity(): ComponentActivity = when(this) {is ComponentActivity -> this;is android.content.ContextWrapper -> baseContext.guideActivity();else -> error("无法取得引导窗口") }
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GuidePlayer(track: GuideTrack, shown: Boolean, initialTime: Float,effects: EffectPreferences, close: () -> Unit) {
    val context = LocalContext.current.guideActivity()
    var foreground by remember { mutableStateOf(true) }
    val motionEnabled = remember { ValueAnimator.areAnimatorsEnabled() }
    var position by rememberSaveable { mutableFloatStateOf(initialTime.coerceIn(0f, totalSeconds(track))) }
    var playing by rememberSaveable { mutableStateOf(motionEnabled && initialTime == 0f) }
    var seekRevision by remember { mutableIntStateOf(0) }
    var help by rememberSaveable { mutableStateOf(false) }
    val cue=remember(context){ActivationSound(context)}
    DisposableEffect(context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) { foreground = false; playing = false;cue.stop() }
            if (event == Lifecycle.Event.ON_START) foreground = true
        }
        context.lifecycle.addObserver(observer)
        onDispose { context.lifecycle.removeObserver(observer);cue.release() }
    }
    LaunchedEffect(playing, foreground, shown, seekRevision) {
        cue.stop()
        if (!playing || !foreground || !shown || !motionEnabled) return@LaunchedEffect
        try {
            var last = withFrameNanos { it }
            while (position < totalSeconds(track)) {
                val now = withFrameNanos { it }
                val next=advance(track,position,(now-last)/1_000_000_000f)
                // Seeking never plays audio; only forward automatic playback crosses this cue.
                if(track==GuideTrack.CLASSIC && position<classicCueSeconds && next>=classicCueSeconds)cue.play()
                position=next;last=now
            }
            playing=false
        } finally {cue.stop()}
    }
    val frame = frameAt(track, position)
    val chapters = chapters(track)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 20.dp)) {
        Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp, bottom = 6.dp).size(32.dp, 4.dp).clip(CircleShape).background(colors.onSurfaceVariant.copy(alpha = .35f)))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(track.shortTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("操作演示", style = MaterialTheme.typography.labelSmall, color = colors.primary)
            IconButton(onClick = close, modifier = Modifier.size(40.dp).testTag("close")) { Symbol("close", description = "关闭指南") }
        }
        Box(Modifier.fillMaxWidth().weight(1f).padding(top = 2.dp, bottom = 8.dp).clip(RoundedCornerShape(24.dp))) {
            AnimatedContent(targetState=frame,contentKey={it.chapter.key},transitionSpec={
                (fadeIn(tween(if(motionEnabled)280 else 0))+slideInHorizontally(tween(if(motionEnabled)400 else 0,easing=FastOutSlowInEasing)){it/14})
                    .togetherWith(fadeOut(tween(if(motionEnabled)200 else 0)))
            },label="guided-scene") {current ->
                TutorialScene(track,current,static=!motionEnabled,modifier=Modifier.fillMaxSize(),effects=effects)
            }
        }
        Text(frame.chapter.caption, style = MaterialTheme.typography.titleSmall, modifier = Modifier.testTag("caption"))
        Text(frame.chapter.detail, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            maxLines = 3, modifier = Modifier.fillMaxWidth().padding(top = 3.dp).clickable { playing=false; help = true }.testTag("detail"))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            chapters.forEachIndexed { index, chapter ->
                Surface(onClick = { cue.stop();position = chapterStart(track, index); seekRevision++; if (!motionEnabled) playing = false },
                    shape = CircleShape, color = if (frame.index == index) colors.primaryContainer else colors.surfaceContainerHigh,
                    modifier = Modifier.heightIn(min = 32.dp).testTag("chapter-$index")) {
                    Text(chapter.label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                }
            }
        }
        if (motionEnabled) {
            Slider(value = position, onValueChange = { cue.stop();playing = false; position = it; seekRevision++ }, valueRange = 0f..totalSeconds(track),
                modifier = Modifier.fillMaxWidth().height(28.dp).testTag("timeline"))
        } else Text("系统已关闭动画 · 点击上方章节阅读静态步骤", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { cue.stop();position = 0f; seekRevision++; playing = motionEnabled }, modifier = Modifier.testTag("replay")) { Symbol("replay", description = "从头重播") }
            if (motionEnabled) FilledTonalButton(onClick = {
                cue.stop()
                if (position >= totalSeconds(track)) { position = 0f; seekRevision++ }
                playing = !playing
            }, modifier = Modifier.testTag("play")) { Symbol(if (playing) "pause" else "play", Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text(if (playing) "暂停" else if (position >= totalSeconds(track)) "再看一次" else "继续") }
            Spacer(Modifier.weight(1f))
            Text("${position.roundToInt().coerceAtMost(totalSeconds(track).toInt())} / ${totalSeconds(track).toInt()} 秒", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.testTag("elapsed"))
        }
    }
    if (help) AlertDialog(onDismissRequest = { help = false }, title = { Text(frame.chapter.caption) }, text = { Text(frame.chapter.detail) }, confirmButton = { TextButton(onClick = { help = false }) { Text("知道了") } })
}
