package com.photerest.app.guide
import com.photerest.app.R

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

private val Ease = CubicBezierEasing(.2f, 0f, 0f, 1f)
internal val LocalPhotos = staticCompositionLocalOf<List<androidx.compose.ui.graphics.ImageBitmap>> { emptyList() }
internal fun phase(p: Float, start: Float, end: Float): Float = Ease.transform(((p - start) / (end - start)).coerceIn(0f, 1f))
private fun mix(a: Float, b: Float, p: Float) = a + (b - a) * p

@Stable internal class SceneTargets {
    var origin by mutableStateOf(Offset.Zero)
    private var root: androidx.compose.ui.layout.LayoutCoordinates?=null
    private val nodes=mutableMapOf<String,androidx.compose.ui.layout.LayoutCoordinates>()
    val rects=mutableStateMapOf<String,Rect>()
    fun attach(value: androidx.compose.ui.layout.LayoutCoordinates) {
        root=value;origin=Offset.Zero
        nodes.toMap().forEach { (key,node) -> capture(key,node) }
    }
    fun capture(key: String,node: androidx.compose.ui.layout.LayoutCoordinates) {
        nodes[key]=node
        val parent=root ?: return
        if(parent.isAttached && node.isAttached)runCatching {parent.localBoundingBoxOf(node,clipBounds=false)}
            .getOrNull()?.let {rects[key]=it}
    }
    fun forget(key: String) {nodes.remove(key);rects.remove(key)}
}
internal val LocalTargets=staticCompositionLocalOf {SceneTargets()}
internal fun Modifier.guideTarget(key: String): Modifier=composed {
    val targets=LocalTargets.current
    DisposableEffect(targets,key) {onDispose {targets.forget(key)}}
    onGloballyPositioned {targets.capture(key,it)}
}

@Composable
internal fun Symbol(kind: String, modifier: Modifier = Modifier, description: String? = null) {
    val color = LocalContentColor.current
    Canvas(modifier.size(20.dp).clearAndSetSemantics { if (description != null) contentDescription = description }) {
        val s = size.minDimension
        fun pt(x: Float, y: Float) = Offset(x * s, y * s)
        fun line(a: Offset, b: Offset) = drawLine(color, a, b, s * .075f, StrokeCap.Round)
        when (kind) {
            "play" -> drawPath(Path().apply { moveTo(s*.32f,s*.2f); lineTo(s*.8f,s*.5f); lineTo(s*.32f,s*.8f); close() }, color)
            "pause" -> { line(pt(.36f,.25f),pt(.36f,.75f)); line(pt(.64f,.25f),pt(.64f,.75f)) }
            "search" -> { drawCircle(color, s*.27f, pt(.43f,.43f),style = Stroke(s*.07f)); line(pt(.63f,.63f),pt(.85f,.85f)) }
            "back" -> { line(pt(.6f,.2f),pt(.3f,.5f)); line(pt(.3f,.5f),pt(.6f,.8f)) }
            "close" -> { line(pt(.25f,.25f),pt(.75f,.75f)); line(pt(.75f,.25f),pt(.25f,.75f)) }
            "check" -> { line(pt(.2f,.5f),pt(.42f,.72f)); line(pt(.42f,.72f),pt(.82f,.28f)) }
            "home" -> { val path=Path().apply { moveTo(s*.18f,s*.45f); lineTo(s*.5f,s*.16f); lineTo(s*.82f,s*.45f); lineTo(s*.82f,s*.85f); lineTo(s*.18f,s*.85f); close() }; drawPath(path,color, style=Stroke(s*.06f)) }
            "person" -> { drawCircle(color,s*.14f,pt(.5f,.3f)); drawRoundRect(color,topLeft=pt(.22f,.55f),size=androidx.compose.ui.geometry.Size(s*.56f,s*.32f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(s*.14f)) }
            "replay" -> { drawArc(color, -60f, 290f, false, pt(.2f,.2f), androidx.compose.ui.geometry.Size(s*.6f,s*.6f), style=Stroke(s*.075f,cap=StrokeCap.Round)); line(pt(.6f,.12f),pt(.79f,.2f)); line(pt(.79f,.2f),pt(.73f,.39f)) }
            "expand", "collapse" -> { val d=if(kind=="expand") 1f else -1f; line(pt(.25f,.5f+d*.15f),pt(.5f,.5f-d*.15f)); line(pt(.5f,.5f-d*.15f),pt(.75f,.5f+d*.15f)) }
            else -> repeat(3) { drawCircle(color,s*.055f,pt(.25f+it*.25f,.5f)) }
        }
    }
}

@Composable
private fun MiniText(text: String, modifier: Modifier = Modifier, strong: Boolean = false, color: Color = LocalContentColor.current, size: Int = 12) {
    Text(text, modifier, fontSize = size.sp, lineHeight = (size+4).sp, fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Normal,
        maxLines = 2, overflow = TextOverflow.Ellipsis, color = color)
}

@Composable
private fun Chip(text: String, active: Boolean = false, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(10.dp), color = if(active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest) {
        MiniText(text, Modifier.padding(horizontal = 10.dp, vertical = 6.dp), strong = active, size = 11)
    }
}

@Composable
private fun MiniButton(text: String, modifier: Modifier = Modifier, light: Boolean = false, press: Float = 0f) {
    val c = MaterialTheme.colorScheme
    Surface(modifier.graphicsLayer { scaleX=1f-.035f*press; scaleY=scaleX }, shape = CircleShape,
        color=if(light)c.primaryContainer else c.primary, contentColor=if(light)c.onPrimaryContainer else c.onPrimary,
        shadowElevation=if(press>0f)0.dp else 1.dp) {
        MiniText(text, Modifier.padding(horizontal=15.dp,vertical=9.dp), strong=true)
    }
}

@Composable
private fun MiniCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier,shape=RoundedCornerShape(18.dp),color=MaterialTheme.colorScheme.surfaceContainer,
        border=androidx.compose.foundation.BorderStroke(.5.dp,MaterialTheme.colorScheme.outlineVariant.copy(alpha=.6f))) {
        Column(Modifier.padding(13.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
    }
}

@Composable
private fun SceneHeader(title: String, badge: String? = null) {
    Row(Modifier.fillMaxWidth().padding(bottom=10.dp),verticalAlignment=Alignment.CenterVertically) {
        ActualIcon("back",true,Modifier.size(17.dp)); Spacer(Modifier.width(7.dp))
        MiniText(title,Modifier.weight(1f),strong=true,size=15)
        if (badge!=null) Chip(badge)
    }
}

@Composable
internal fun Photo(index: Int, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Crop) {
    val photos=LocalPhotos.current
    if(photos.size==6) Image(photos[index.mod(6)], "演示照片", modifier.clip(RoundedCornerShape(12.dp)), contentScale=scale)
    else Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest,RoundedCornerShape(12.dp)))
}

@Composable
private fun Thumbnails(modifier: Modifier = Modifier, indices: List<Int> = listOf(0,1,2)) {
    Row(modifier,horizontalArrangement=Arrangement.spacedBy(5.dp)) { indices.forEach { Photo(it,Modifier.weight(1f).fillMaxHeight()) } }
}

/** Coordinates live in the scene's normalized space, so the finger always follows its target. */
@Composable
internal fun Touch(p: Float, arrive: Float, x: Float, y: Float, startX: Float=.86f, startY: Float=.9f, label: String="点击", target: String? = null) {
    val movement = phase(p,arrive-.14f,arrive)
    val fade = (phase(p,arrive-.16f,arrive-.13f) * (1f-phase(p,arrive+.16f,arrive+.21f)))
    val pulse = phase(p,arrive,arrive+.12f)
    val primary = MaterialTheme.colorScheme.primary
    val targets = LocalTargets.current
    val measured = target?.let { targets.rects[it]?.center?.minus(targets.origin) }
    if(target!=null && measured==null)return
    Canvas(Modifier.fillMaxSize()) {
        val end = measured ?: Offset(size.width*x,size.height*y)
        val at=Offset(mix(size.width*startX,end.x,movement),mix(size.height*startY,end.y,movement))
        drawCircle(primary.copy(alpha=.12f*fade*(1f-pulse)),(17f+22f*pulse)*density,at)
        drawCircle(primary.copy(alpha=.6f*fade*(1f-pulse)),(12f+20f*pulse)*density,at,style=Stroke(1.2f*density))
        drawCircle(Color.Black.copy(alpha=.1f*fade),10f*density,at+Offset(0f,2f*density))
        drawCircle(Color.White.copy(alpha=fade),9f*density,at)
        drawCircle(primary.copy(alpha=fade),5f*density,at)
    }
    if(label.isBlank())return
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density=androidx.compose.ui.platform.LocalDensity.current
        val endX=measured?.let { with(density) { it.x.toDp() } } ?: maxWidth*x
        val endY=measured?.let { with(density) { it.y.toDp() } } ?: maxHeight*y
        Surface(Modifier.offset(x=maxWidth*startX*(1f-movement)+endX*movement-18.dp,y=maxHeight*startY*(1f-movement)+endY*movement-34.dp)
            .graphicsLayer { alpha=fade },shape=CircleShape,color=primary,contentColor=MaterialTheme.colorScheme.onPrimary) {
            MiniText(label,Modifier.padding(horizontal=7.dp,vertical=3.dp),size=9)
        }
    }
}

/** The 0.5 local close-up presentation, with retained native artwork and blank animated keys. */
@Composable
internal fun TutorialScene(track: GuideTrack,frame: TimelineFrame,static: Boolean,modifier: Modifier,effects: EffectPreferences) {
    BoxWithConstraints(modifier) {
        val keyboardHeight=(maxHeight*.28f).coerceIn(72.dp,128.dp)
        CompositionLocalProvider(LocalGuideKeyboardHeight provides keyboardHeight) {
            if(track==GuideTrack.CLASSIC)ClassicTutorialScene(frame,static,effects,Modifier.fillMaxSize())
            else {
                val c=MaterialTheme.colorScheme
                val targets=remember(frame.chapter.key){SceneTargets()}
                val p=if(static).97f else frame.local
                Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(c.primaryContainer.copy(alpha=.6f),c.surfaceContainerHighest.copy(alpha=.5f))))) {
                    CompositionLocalProvider(LocalTargets provides targets) {
                        Box(Modifier.fillMaxSize().padding(12.dp).shadow(4.dp,RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                            .background(c.surface).onGloballyPositioned {targets.attach(it)}) {
                            when(frame.chapter.key) {
                                "enable" -> EnableScene(p)
                                "prepare" -> PrepareScene(p)
                                "entry" -> EntryScene(p)
                                "album" -> AlbumScene(p)
                                "query" -> QueryScene(p)
                                "result" -> ResultScene(p)
                                "extension" -> ExtensionScene(p)
                                "photo" -> PhotoScene(p)
                                "consent" -> ConsentScene(p)
                                "online" -> OnlineScene(p)
                                "history" -> HistoryScene(p)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun EnableScene(p: Float) {
    val open=phase(p,.23f,.32f)
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(14.dp).graphicsLayer {alpha=1f-open;translationX=-20.dp.toPx()*open}) {
            SceneHeader("设置")
            MiniCard {MiniText("外观",strong=true);MiniText("主题与界面风格",size=11)}
            Spacer(Modifier.height(8.dp))
            MiniCard(Modifier.guideTarget("fi-entry")) {Row(verticalAlignment=Alignment.CenterVertically) {FiIcon(Modifier.size(30.dp));MiniText("φ 智能",Modifier.padding(start=8.dp).weight(1f),strong=true);MiniText("›")}}
        }
        Column(Modifier.fillMaxSize().padding(14.dp).graphicsLayer {alpha=open;translationX=25.dp.toPx()*(1f-open)}) {
            SceneHeader("φ 智能")
            MiniCard {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    FiIcon(Modifier.size(39.dp));Column(Modifier.weight(1f).padding(start=9.dp)) {MiniText("启用 φ 智能",strong=true);MiniText(if(p>.66f)"已开启" else "你的照片，多一种找法",size=10)}
                    Box(Modifier.guideTarget("fi-switch")) {Switch(p>.66f,onCheckedChange=null,modifier=Modifier.size(38.dp,26.dp))}
                }
            }
            Spacer(Modifier.height(8.dp));MiniCard {MiniText("本地 AI",strong=true);MiniText("准备共享模型中心和本地模型",size=10)}
        }
        Touch(p,.21f,.44f,.62f,label="打开",target="fi-entry")
        if(p>.4f)Touch(p,.63f,.83f,.43f,label="开启",target="fi-switch")
    }
}

@Composable private fun PrepareScene(p: Float) {
    val stage=if(p<.33f)0 else if(p<.63f)1 else 2
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        SceneHeader(if(stage<2)"本地 AI" else "Photerest AI Hub")
        MiniCard {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Surface(shape=RoundedCornerShape(12.dp),color=MaterialTheme.colorScheme.primaryContainer) {ActualIcon(if(stage==2)"check" else "home",true,Modifier.padding(9.dp).size(22.dp))}
                Column(Modifier.weight(1f).padding(start=10.dp)) {
                    MiniText(if(stage==2)"共享模型" else "共享模型中心",strong=true)
                    MiniText(when(stage){0->"尚未安装共享组件";1->"系统安装确认";else->if(p>.88f)"模型已就绪" else "准备模型 · 演示"},size=10)
                }
            }
            when(stage) {
                0 -> MiniButton("选择本地组件安装包",Modifier.guideTarget("install-pick"))
                1 -> {MiniText("选择配套 APK 后，请在系统页面确认安装。",size=11);MiniButton("请求系统安装",Modifier.guideTarget("install-confirm"))}
                else -> {LinearProgressIndicator(progress={phase(p,.66f,.88f)},modifier=Modifier.fillMaxWidth().height(5.dp));MiniText(if(p>.88f)"Alpha 与其他客户端可复用" else "在中心下载或导入模型",size=10)}
            }
        }
    }
    if(stage==0)Touch(p,.23f,.44f,.66f,label="选择",target="install-pick")
    if(stage==1)Touch(p,.51f,.43f,.74f,label="安装",target="install-confirm")
}

@Composable private fun MiniNav(activeSearch: Boolean) {
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(vertical=8.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
        listOf("home" to "主页","search" to "搜索","person" to "个人").forEach { (icon,label) ->
            Column(Modifier.then(if(icon=="search")Modifier.guideTarget("nav-search") else Modifier),horizontalAlignment=Alignment.CenterHorizontally) {
                Surface(color=if((icon=="search")==activeSearch && icon!="person")MaterialTheme.colorScheme.primaryContainer else Color.Transparent,shape=CircleShape) {
                    ActualIcon(icon,true,Modifier.padding(horizontal=14.dp,vertical=3.dp).size(17.dp))
                }
                MiniText(label,size=9)
            }
        }
    }
}

@Composable private fun EntryScene(p: Float) {
    val open=phase(p,.39f,.48f)
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(14.dp).weight(1f)) {
            SceneHeader(if(open>.5f)"φ 智能搜索" else "Photerest Alpha",if(open>.5f)"BETA" else null)
            if(open<.5f)Thumbnails(Modifier.fillMaxWidth().weight(1f)) else MiniCard {
                Row(verticalAlignment=Alignment.CenterVertically) {FiIcon(Modifier.size(36.dp));Column(Modifier.padding(start=9.dp)) {MiniText("本地 AI",strong=true);MiniText("模型已连接 · 共享中心",size=10)}}
                MiniText("接下来，选择要查找的相册",size=11)
            }
        }
        MiniNav(open>.5f)
    }
    Touch(p,.38f,.5f,.86f,label="搜索",target="nav-search")
}

@Composable private fun AlbumScene(p: Float) {
    val picker=phase(p,.23f,.3f)*(1f-phase(p,.48f,.55f))
    val analyzed=phase(p,.72f,.92f)
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        SceneHeader("φ 智能搜索","BETA")
        MiniCard {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Thumbnails(Modifier.size(66.dp,36.dp),listOf(0,1))
                Column(Modifier.weight(1f).padding(start=9.dp)) {MiniText(if(p>.5f)"旅行与日常" else "全部相册",strong=true);MiniText(if(p>.92f)"已分析 6 张" else if(p>.72f)"分析中 ${(6*analyzed).toInt()} / 6" else "6 张照片",size=10)}
                MiniText("更换",Modifier.guideTarget("album-change"),color=MaterialTheme.colorScheme.primary,strong=true)
            }
            if(p<.72f)MiniButton("分析 6 张照片",Modifier.fillMaxWidth().guideTarget("analyze"),press=sin(phase(p,.68f,.74f)*PI).toFloat())
            else {LinearProgressIndicator(progress={analyzed},modifier=Modifier.fillMaxWidth().height(5.dp));MiniText(if(analyzed>=1f)"可搜索" else "首次分析需要一些时间",size=10)}
        }
        Spacer(Modifier.height(8.dp));Chip(if(p>.92f)"现在可以输入描述了" else "分析过程已缩短",p>.92f)
    }
    if(picker>0f)Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha=.18f*picker))) {
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().graphicsLayer {translationY=80.dp.toPx()*(1f-picker)}.background(MaterialTheme.colorScheme.surfaceContainerLow,RoundedCornerShape(topStart=18.dp,topEnd=18.dp)).padding(16.dp)) {
            MiniText("选择相册",strong=true,size=14);Spacer(Modifier.height(10.dp))
            Row(Modifier.guideTarget("album-choice"),verticalAlignment=Alignment.CenterVertically) {Photo(0,Modifier.size(40.dp));MiniText("旅行与日常",Modifier.weight(1f).padding(start=12.dp),strong=true);MiniText("6 张")}
        }
    }
    Touch(p,.22f,.85f,.41f,label="更换",target="album-change")
    if(p>.31f && p<.58f)Touch(p,.46f,.46f,.78f,label="选择",target="album-choice")
    if(p>.55f)Touch(p,.69f,.5f,.65f,label="分析",target="analyze")
}

@Composable private fun QueryScene(p: Float) {
    val query=guideQuery(p,.3f,.53f)
    val result=phase(p,.64f,.75f)
    val keyboard=phase(p,.22f,.25f)*(1f-phase(p,.60f,.64f))
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        SceneHeader("φ 智能搜索","BETA")
        Row(Modifier.fillMaxWidth().guideTarget("query").border(if(p>.24f)1.5.dp else 1.dp,if(p>.24f)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,RoundedCornerShape(16.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
            ActualIcon("search",true,Modifier.size(19.dp));Spacer(Modifier.width(10.dp))
            MiniText(if(query.isEmpty())"搜索照片，例如：海边、猫、夜景" else "$query│",size=12,color=if(query.isEmpty())MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.height(9.dp))
        if(result>0f) {MiniText("找到 2 张相关照片",strong=true,size=11);Thumbnails(Modifier.padding(top=7.dp).fillMaxWidth().weight(1f).graphicsLayer {alpha=result;translationY=16.dp.toPx()*(1f-result)},listOf(0,3))}
        else {
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {Chip("海边");Chip("夜景");Chip("猫")}
            MiniText(if(p>.53f)"停顿片刻，自动搜索…" else "用几个词，描述你记得的画面",Modifier.padding(top=12.dp),size=11,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
        }
        GuideKeyboard(keyboard,p,.3f,.53f)
    }
    Touch(p,.26f,.49f,.34f,label="输入",target="query")
}

@Composable private fun ResultScene(p: Float) {
    val open=phase(p,.26f,.4f)*(1f-phase(p,.73f,.87f))
    val flying=p>=.26f && p<.87f
    val targets=LocalTargets.current
    val density=androidx.compose.ui.platform.LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val fullWidth=maxWidth;val fullHeight=maxHeight
        Column(Modifier.padding(14.dp).fillMaxSize()) {
            SceneHeader("与「海边」相关的照片")
            Row(Modifier.fillMaxWidth().weight(1f),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                Box(Modifier.weight(1f).fillMaxHeight().guideTarget("result-source")) {Photo(0,Modifier.fillMaxSize().testTag("result-source-image"))}
                Photo(3,Modifier.weight(1f).fillMaxHeight())
            }
        }
        if(open>0f)Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface.copy(alpha=open)))
        val source=targets.rects["result-source"]
        if(flying && source!=null) {
            val left=with(density){source.left.toDp()};val top=with(density){source.top.toDp()}
            val width=with(density){source.width.toDp()};val height=with(density){source.height.toDp()}
            Photo(0,Modifier.offset(x=left*(1f-open),y=top*(1f-open)).width(width*(1f-open)+fullWidth*open).height(height*(1f-open)+fullHeight*open).testTag("result-flight-image"))
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().graphicsLayer {alpha=phase(open,.8f,1f)}.background(MaterialTheme.colorScheme.surface.copy(alpha=.93f)).padding(9.dp),verticalAlignment=Alignment.CenterVertically) {
            ActualIcon("share",true,Modifier.size(19.dp));Spacer(Modifier.width(12.dp));ActualIcon("open",true,Modifier.size(19.dp));Spacer(Modifier.weight(1f));MiniButton("收藏")
        }
        Surface(Modifier.padding(9.dp).graphicsLayer {alpha=phase(open,.8f,1f)}.guideTarget("detail-back"),shape=CircleShape,color=MaterialTheme.colorScheme.surface.copy(alpha=.9f)) {ActualIcon("back",true,Modifier.padding(7.dp).size(16.dp))}
    }
    Touch(p,.25f,.25f,.57f,label="查看",target="result-source")
    if(p>.52f)Touch(p,.72f,.08f,.1f,label="返回",target="detail-back")
}

@Composable private fun ExtensionScene(p: Float) {
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        SceneHeader("Google 联网搜图","BETA")
        MiniCard {Row(verticalAlignment=Alignment.CenterVertically) {
            Image(painterResource(R.drawable.guide_search_google),null,Modifier.size(27.dp));Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {MiniText("启用 Google 扩展",strong=true);MiniText("φ 已开启 · 设备已授权",size=10)}
            Box(Modifier.guideTarget("google-switch")) {Switch(p>.58f,null,Modifier.size(38.dp,26.dp))}
        }}
        MiniText("每次新搜索前，都需要确认上传。",Modifier.padding(top=12.dp),strong=true,size=11)
        MiniText("仅已授权设备可用；其他设备会显示不可用原因。",Modifier.padding(top=5.dp),size=10,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Touch(p,.52f,.84f,.43f,label="开启",target="google-switch")
}

@Composable private fun SearchBubble(modifier: Modifier=Modifier,press: Float=0f) {
    Box(modifier.graphicsLayer {scaleX=1-.07f*press;scaleY=scaleX}) {
        Surface(shape=RoundedCornerShape(13.dp),color=MaterialTheme.colorScheme.primaryContainer.copy(alpha=.94f),shadowElevation=4.dp) {ActualIcon("search",true,Modifier.padding(12.dp).size(22.dp))}
        Surface(Modifier.align(Alignment.TopEnd).offset(x=4.dp,y=(-5).dp),shape=RoundedCornerShape(4.dp),color=MaterialTheme.colorScheme.primaryContainer) {MiniText("BETA",Modifier.padding(horizontal=3.dp),size=7)}
    }
}
@Composable private fun PhotoScene(p: Float) {
    Box(Modifier.fillMaxSize()) {
        Photo(0,Modifier.fillMaxSize())
        Surface(Modifier.padding(10.dp),shape=CircleShape,color=MaterialTheme.colorScheme.surface.copy(alpha=.9f)) {ActualIcon("back",true,Modifier.padding(8.dp).size(16.dp))}
        SearchBubble(Modifier.align(Alignment.BottomEnd).padding(12.dp).guideTarget("photo-search"),sin(phase(p,.6f,.7f)*PI).toFloat())
        Surface(Modifier.align(Alignment.TopCenter).padding(top=12.dp),shape=CircleShape,color=MaterialTheme.colorScheme.surface.copy(alpha=.95f)) {MiniText("照片详情",Modifier.padding(horizontal=10.dp,vertical=5.dp),size=10)}
    }
    Touch(p,.6f,.88f,.8f,label="搜图",target="photo-search")
}

@Composable private fun ConsentScene(p: Float) {
    val open=phase(p,0f,.1f);val approved=phase(p,.68f,.77f)
    Box(Modifier.fillMaxSize()) {
        Photo(0,Modifier.fillMaxSize());Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha=.25f)))
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(.94f).graphicsLayer {translationY=80.dp.toPx()*(1f-open)}.background(MaterialTheme.colorScheme.surfaceContainerLow,RoundedCornerShape(topStart=22.dp,topEnd=22.dp)).padding(14.dp)) {
            if(approved<.5f) {
                Box(Modifier.fillMaxWidth().height(36.dp)) {MiniText("关闭",Modifier.align(Alignment.CenterStart),size=10);Photo(0,Modifier.align(Alignment.Center).size(29.dp));Image(painterResource(R.drawable.guide_search_google),null,Modifier.align(Alignment.CenterEnd).size(21.dp))}
                MiniText("使用 Google 搜图",Modifier.padding(top=8.dp),strong=true,size=14)
                MiniText("上传这张照片的缩放副本，\n并消耗 1 次共享额度。",Modifier.padding(top=6.dp),size=11)
                Spacer(Modifier.weight(1f));MiniButton("允许搜图（消耗 1 次）",Modifier.fillMaxWidth().guideTarget("consent"),press=sin(phase(p,.68f,.75f)*PI).toFloat())
            } else {
                MiniText("正在搜图",strong=true,size=15);Spacer(Modifier.height(12.dp));LinearProgressIndicator(progress={phase(p,.77f,1f)},modifier=Modifier.fillMaxWidth())
                MiniText("请稍候 · 加载过程已缩短",Modifier.padding(top=10.dp),size=11);Spacer(Modifier.weight(1f));Chip("仅演示 · 未实际上传")
            }
        }
    }
    Touch(p,.68f,.5f,.82f,label="确认",target="consent")
}

@Composable private fun OnlineScene(p: Float) {
    val scroll=phase(p,.28f,.48f);val source=phase(p,.72f,.82f)
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        SceneHeader(if(source>.5f)"图片来源 · 演示" else "相关图片","Google")
        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp))) {
            Column(Modifier.fillMaxWidth().graphicsLayer {translationY=-54.dp.toPx()*scroll},verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Thumbnails(Modifier.fillMaxWidth().height(104.dp),listOf(0,3));Thumbnails(Modifier.fillMaxWidth().height(104.dp),listOf(4,5))
            }
            if(source>0f)Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface.copy(alpha=source))) {
                Photo(3,Modifier.fillMaxWidth().weight(1f).graphicsLayer {alpha=source;scaleX=.94f+.06f*source;scaleY=scaleX});MiniText("图片来源页面",Modifier.padding(top=5.dp),size=10)
            }
        }
    }
    if(p>.15f && p<.58f)Touch(p,.3f,.68f,.72f-.28f*scroll,label="上拉")
    if(p>.53f)Touch(p,.71f,.72f,.4f,label="来源")
}

@Composable private fun HistoryScene(p: Float) {
    val open=phase(p,.23f,.36f)
    Box(Modifier.fillMaxSize()) {
        Photo(0,Modifier.fillMaxSize());SearchBubble(Modifier.align(Alignment.BottomEnd).padding(12.dp).guideTarget("history-search"))
        Column(Modifier.fillMaxSize().graphicsLayer {translationY=size.height*(1f-open)}.background(MaterialTheme.colorScheme.surfaceContainerLow,RoundedCornerShape(topStart=20.dp,topEnd=20.dp)).padding(14.dp)) {
            SceneHeader("已保存的搜索结果")
            Surface(shape=CircleShape,color=MaterialTheme.colorScheme.secondaryContainer) {Row(Modifier.padding(horizontal=10.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {ActualIcon("check",true,Modifier.size(14.dp));MiniText("再次查看不消耗额度",Modifier.padding(start=6.dp),strong=true,size=10)}}
            Thumbnails(Modifier.padding(top=10.dp).fillMaxWidth().weight(1f),listOf(0,3))
        }
    }
    Touch(p,.22f,.88f,.8f,label="再打开",target="history-search")
}

