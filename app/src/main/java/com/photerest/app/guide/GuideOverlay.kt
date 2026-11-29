package com.photerest.app.guide
import com.photerest.app.R
import android.animation.ValueAnimator
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

/** Same-window fixed drawer. No Activity, Dialog, test navigation, network or real IME. */
@Composable internal fun GuideOverlay(config: GuideConfig,dismiss: ()->Unit,local: ()->Unit,google: (() -> Unit)?=null) {
 val context=LocalContext.current
 val photos by produceState<List<androidx.compose.ui.graphics.ImageBitmap>>(emptyList()) {
  value=withContext(Dispatchers.Default) {listOf(R.drawable.guide_sample_beach,R.drawable.guide_sample_cat,R.drawable.guide_sample_night,R.drawable.guide_sample_coast,R.drawable.guide_sample_mountain,R.drawable.guide_sample_forest).map {BitmapFactory.decodeResource(context.resources,it,BitmapFactory.Options().apply {inSampleSize=2}).asImageBitmap()}}
 }
 val scope=rememberCoroutineScope();val density=LocalDensity.current
 val motion=remember {ValueAnimator.areAnimatorsEnabled()}
 var visible by remember {mutableStateOf(false)};var closing by remember {mutableStateOf(false)}
 var track by remember {mutableStateOf(if(config.alpha)GuideTrack.LOCAL else GuideTrack.CLASSIC)}
 var drag by remember {mutableFloatStateOf(0f)}
 val move=remember {Animatable(0f)}
 val opening by animateFloatAsState(if(visible)1f else 0f,tween(if(motion)360 else 0,easing=FastOutSlowInEasing),label="guide-entry")
 val effects=remember(config){EffectPreferences(config)}
 LaunchedEffect(Unit) {visible=true}
 BoxWithConstraints(Modifier.fillMaxSize()) {
  val height=maxHeight*.88f
  fun close(after: ()->Unit={}) {
   if(closing)return
   closing=true
   scope.launch {
    move.snapTo(drag);drag=0f
    move.animateTo(with(density){height.toPx()},tween(if(motion)280 else 0,easing=FastOutSlowInEasing))
    dismiss();after()
   }
  }
  Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha=.38f*opening)).clickable {close()})
  Surface(Modifier.align(Alignment.BottomCenter).widthIn(max=640.dp).fillMaxWidth().height(height)
   .graphicsLayer {translationY=size.height*(1f-opening)+drag+move.value}
   .draggable(rememberDraggableState {if(!closing)drag=(drag+it).coerceAtLeast(0f)},Orientation.Vertical,onDragStopped={speed ->
    if(drag>with(density){72.dp.toPx()} || speed>with(density){900.dp.toPx()})close()
    else scope.launch {move.snapTo(drag);drag=0f;move.animateTo(0f,tween(if(motion)280 else 0))}
   }),shape=RoundedCornerShape(topStart=32.dp,topEnd=32.dp),color=if(config.alpha)MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface) {
   CompositionLocalProvider(LocalPhotos provides photos) {
    Column(Modifier.fillMaxSize()) {
     Row(Modifier.fillMaxWidth().padding(horizontal=20.dp),verticalAlignment=Alignment.CenterVertically) {
      if(config.alpha && google!=null) {
       FilterChip(selected=track==GuideTrack.LOCAL,onClick={track=GuideTrack.LOCAL},label={Text("本地搜图")})
       Spacer(Modifier.width(8.dp));FilterChip(selected=track==GuideTrack.GOOGLE,onClick={track=GuideTrack.GOOGLE},label={Text("Google")})
      } else Text("φ 智能",modifier=Modifier.weight(1f),style=MaterialTheme.typography.labelLarge)
      Spacer(Modifier.weight(1f))
      TextButton(onClick={close {if(track==GuideTrack.GOOGLE)google?.invoke() else local()}}) {Text(if(track==GuideTrack.GOOGLE)"扩展设置" else "前往使用")}
     }
     Box(Modifier.weight(1f).fillMaxWidth()) {
      if(photos.size<6)Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){CircularProgressIndicator()}
      else key(track) {GuidePlayer(track,visible && opening>.98f && !closing,0f,effects) {close()}}
     }
    }
   }
  }
  BackHandler {close()}
 }
}
