package com.photerest.app

import android.animation.ValueAnimator
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.photerest.ai.ModelSpec
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import kotlin.math.*

@Composable
internal fun FiDisabledSheet(dismiss: () -> Unit, settings: () -> Unit) {
    OnlineTheme {
        FiSheet("fi-disabled-sheet",dismiss) { close ->
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=24.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FiIcon(Modifier.size(100.dp),disabled = true)
                Text("φ 智能尚未开启",style = MaterialTheme.typography.headlineSmall)
                Text("开启后，可以用文字寻找本机照片，或使用已获授权的 Google 扩展。",style = MaterialTheme.typography.bodyLarge)
            }
            TapButton(onClick = { close(settings) }, modifier = Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=8.dp).testTag("fi-go-settings")) {
                Text("前往设置并启用 φ 智能")
            }
            TapTextButton(onClick = { close {} }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("暂不开启") }
        }
    }
}

@Composable
internal fun FiGuideSheet(dismiss: ()->Unit,local: ()->Unit,google: ()->Unit) {
 com.photerest.app.guide.GuideOverlay(alphaGuideConfig(),dismiss,local,google)
}
