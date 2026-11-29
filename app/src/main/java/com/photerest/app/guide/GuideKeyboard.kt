package com.photerest.app.guide
import com.photerest.app.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.math.PI

internal val LocalGuideKeyboardHeight=staticCompositionLocalOf {112.dp}

/** One deterministic typing score drives both empty keycaps and the query text. No IME calls. */
internal fun guideQuery(time: Float,start: Float,end: Float): String {
    val p=((time-start)/(end-start)).coerceIn(0f,1f)
    return when {p<.42f -> "";p<.94f -> "海";else -> "海边"}
}

@Composable
internal fun GuideKeyboard(visible: Float,time: Float,typingStart: Float,typingEnd: Float,modifier: Modifier=Modifier) {
    if(visible<=0f)return
    val dark=MaterialTheme.colorScheme.background.luminance()<.5f
    val base=if(dark)Color(0xff191b20) else Color(0xffe8ecf2)
    val key=if(dark)Color(0xff30343d) else Color(0xfffafcff)
    val blue=if(dark)Color(0xff234a79) else Color(0xffb8d9ff)
    val stroke=(typingEnd-typingStart)/6f
    val sequence=listOf(1 to 5,0 to 0,0 to 7,2 to 3,0 to 7,1 to 5)
    val index=((time-typingStart)/stroke).toInt()
    val local=if(time in typingStart..typingEnd)((time-typingStart)/stroke-index).coerceIn(0f,1f) else 1f
    val active=if(time>=typingStart && time<typingEnd)sequence.getOrNull(index) else null
    val pressure=sin(PI*local.coerceAtMost(1f)).toFloat().coerceAtLeast(0f)
    val height=LocalGuideKeyboardHeight.current
    Column(modifier.fillMaxWidth().height(height*visible).graphicsLayer {alpha=visible}
        .background(base,RoundedCornerShape(topStart=16.dp,topEnd=16.dp)).padding(horizontal=6.dp,vertical=6.dp),
        verticalArrangement=Arrangement.spacedBy(4.dp)) {
        listOf(10,9,7).forEachIndexed {row,count ->
            Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal=if(row==1)13.dp else if(row==2)29.dp else 0.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                repeat(count) {col ->
                    val selected=active==(row to col)
                    Box(Modifier.weight(1f).fillMaxHeight().graphicsLayer {
                        if(selected) {scaleX=1f-.07f*pressure;scaleY=1f-.09f*pressure;translationY=1.5.dp.toPx()*pressure}
                    }.background(if(selected)androidx.compose.ui.graphics.lerp(key,blue,pressure) else key,RoundedCornerShape(7.dp)))
                }
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            listOf(1f,1f,4.4f,1.6f).forEach {weight ->Box(Modifier.weight(weight).fillMaxHeight().background(key,RoundedCornerShape(7.dp)))}
        }
    }
}
