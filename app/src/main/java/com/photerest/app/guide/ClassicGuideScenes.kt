package com.photerest.app.guide
import com.photerest.app.R

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Restored 0.5 close-ups; native icons and the shared blank keyboard remain. */
@Composable internal fun ClassicTutorialScene(frame: TimelineFrame,static: Boolean,effects: EffectPreferences,modifier: Modifier) {
    val outer=MaterialTheme.colorScheme
    val dark=outer.background.luminance()<.5f
    val bg=if(dark)Color.Black else Color(0xfffafaf8)
    val fg=if(dark)Color.White else Color(0xff171717)
    val panel=if(dark)Color(0xff242426) else Color(0xffecece9)
    val targets=remember(frame.chapter.key){SceneTargets()}
    val time=if(static)frame.chapter.duration-.01f else frame.local*frame.chapter.duration
    MaterialTheme(colorScheme=outer.copy(background=bg,surface=bg,onSurface=fg,onBackground=fg,primary=fg,onPrimary=bg,surfaceContainer=panel,onSurfaceVariant=fg.copy(alpha=.6f))) {
        CompositionLocalProvider(LocalTargets provides targets,LocalContentColor provides fg) {
            Box(modifier.background(bg).onGloballyPositioned {targets.attach(it)}) {
                when(frame.chapter.key) {
                    "classic-enable" -> ClassicEnable(time)
                    "classic-prepare" -> ClassicPrepare(time)
                    "classic-entry" -> ClassicEntry(time)
                    "classic-album" -> ClassicAlbum(time)
                    "classic-query" -> ClassicQuery(time)
                    "classic-shortcut" -> ClassicShortcut(time,static,effects)
                    "classic-result" -> ClassicResult(time,effects)
                    "classic-exit" -> ClassicExit(time,effects)
                }
            }
        }
    }
}

@Composable private fun CText(text: String,modifier: Modifier=Modifier,size: Int=12,bold: Boolean=false,muted: Boolean=false) {
    Text(text,modifier,fontSize=size.sp,lineHeight=(size+5).sp,fontWeight=if(bold)FontWeight.Bold else FontWeight.Normal,
        color=LocalContentColor.current.copy(alpha=if(muted).6f else 1f),maxLines=2,overflow=TextOverflow.Ellipsis)
}
// Reuse measured targets while giving instructional touch labels a readable ~1s lifetime.
@Composable private fun CTouch(t: Float,arrive: Float,x: Float,y: Float,label: String,target: String) {
    Touch(t/6f,arrive/6f,x,y,label=label,target=target)
}
@Composable private fun CHeader(title: String,back: Boolean=true) {
    Row(Modifier.fillMaxWidth().padding(bottom=12.dp),verticalAlignment=Alignment.CenterVertically) {
        if(back) {ActualIcon("back",false,Modifier.size(21.dp));Spacer(Modifier.width(9.dp))}
        CText(title,Modifier.weight(1f),size=23,bold=true)
    }
}
@Composable private fun CCard(modifier: Modifier=Modifier,content: @Composable ColumnScope.()->Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainer).padding(13.dp),
        verticalArrangement=Arrangement.spacedBy(9.dp),content=content)
}
@Composable private fun CButton(text: String,modifier: Modifier=Modifier) {
    Box(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.onSurface,CircleShape).padding(horizontal=13.dp,vertical=11.dp),contentAlignment=Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.surface) {CText(text,bold=true)}
    }
}
@Composable internal fun ClassicGuideNav(pressure: Float=0f,searchTarget: String="classic-search",selectedSearch: Boolean=false,selectedHome: Boolean=true,backdrop: LabBackdrop?=null,effects: EffectPreferences?=null) {
    val c=MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(bottom=16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp,Alignment.CenterHorizontally)) {
        listOf("home","search","person").forEach {icon ->
            Box(Modifier.size(68.dp).then(if(icon=="search")Modifier.guideTarget(searchTarget) else Modifier)
                .graphicsLayer {if(icon=="search") {scaleX=1f-.1f*pressure;scaleY=1f-.08f*pressure;translationY=2.dp.toPx()*pressure}}
                .then(if(effects!=null)Modifier.labGlass(backdrop,effects,c.surfaceContainer,c.background,false,forceClassic=true,cornerRadius=24.dp) else Modifier.clip(RoundedCornerShape(24.dp)).background(c.surfaceContainer.copy(alpha=.9f))),contentAlignment=Alignment.Center) {
                if(icon=="person")Photo(1,Modifier.size(34.dp).clip(CircleShape)) else ActualIcon(icon,false,Modifier.size(if(icon=="home")31.dp else 30.dp),selected=if(icon=="search")selectedSearch else selectedHome)
            }
        }
    }
}
@Composable private fun CPhotoGrid(modifier: Modifier=Modifier) {
    Row(modifier,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        listOf(listOf(0,4),listOf(3,5)).forEach {column ->
            Column(Modifier.weight(1f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Photo(column[0],Modifier.weight(1.2f).fillMaxWidth())
                Photo(column[1],Modifier.weight(.85f).fillMaxWidth())
            }
        }
    }
}
@Composable private fun CSearchField(text: String,modifier: Modifier=Modifier) {
    Row(modifier.fillMaxWidth().clip(SearchInputShape).background(MaterialTheme.colorScheme.surfaceContainer).padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
        ActualIcon("search",true,Modifier.size(20.dp));CText(text,Modifier.weight(1f).padding(start=10.dp),size=13)
    }
}

@Composable private fun ClassicEnable(t: Float) {
    val sheet=phase(t,1.6f,2.1f);val fi=phase(t,4.1f,4.5f);val enabled=phase(t,6.2f,6.4f)
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            CText("个人主页",Modifier.weight(1f),size=25,bold=true);CText("编辑资料",size=11)
            ActualIcon("settings",false,Modifier.padding(start=12.dp).size(23.dp).guideTarget("classic-settings"))
        }
        Spacer(Modifier.height(17.dp));Photo(1,Modifier.align(Alignment.CenterHorizontally).size(67.dp).clip(CircleShape))
        CText("Photerest",Modifier.align(Alignment.CenterHorizontally).padding(top=8.dp),size=22,bold=true)
        CText("12 张收藏 · 1 个收藏夹",Modifier.align(Alignment.CenterHorizontally),muted=true)
        Spacer(Modifier.height(12.dp));CText("我收藏的图片     收藏夹",bold=true)
        CPhotoGrid(Modifier.weight(1f).padding(top=10.dp))
    }
    if(sheet>0f && fi<1f)Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.25f*sheet))) {
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().graphicsLayer {alpha=1f-fi;translationY=180.dp.toPx()*(1f-sheet)}
            .background(MaterialTheme.colorScheme.surfaceContainer,RoundedCornerShape(topStart=24.dp,topEnd=24.dp)).padding(17.dp),verticalArrangement=Arrangement.spacedBy(15.dp)) {
            CText("设置",size=23,bold=true);CText("外观与触感",bold=true);CText("毛玻璃     点击震动",muted=true)
            Row(Modifier.fillMaxWidth().guideTarget("classic-fi-entry"),verticalAlignment=Alignment.CenterVertically) {FiIcon(Modifier.size(31.dp));CText("φ 智能",Modifier.weight(1f).padding(start=10.dp),size=16,bold=true);CText("›")}
        }
    }
    if(fi>0f)Column(Modifier.fillMaxSize().graphicsLayer {alpha=fi;translationY=35.dp.toPx()*(1f-fi)}.background(MaterialTheme.colorScheme.surface).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        CHeader("φ 智能")
        CCard {
            Row(verticalAlignment=Alignment.CenterVertically) {
                FiIcon(Modifier.size(39.dp));CText("启用 φ 智能",Modifier.weight(1f).padding(start=9.dp),size=16,bold=true)
                Box(Modifier.guideTarget("classic-fi-switch")) {Switch(enabled>.5f,null,Modifier.size(39.dp,24.dp))}
            }
            CText(if(enabled>.5f)"已开启 · 本地与联网功能分别管理" else "让你的照片多一种找法",muted=true)
        }
        CCard {CText("本地 AI",bold=true);CText("共享模型中心与组件准备",muted=true)}
        CText("联网识图 · Beta",muted=true)
    }
    CTouch(t,1.6f,.9f,.08f,label="设置",target="classic-settings")
    if(t>2.1f)CTouch(t,4.1f,.5f,.82f,label="φ 智能",target="classic-fi-entry")
    if(t>4.5f)CTouch(t,6.2f,.87f,.28f,label="开启",target="classic-fi-switch")
}

@Composable private fun ClassicPrepare(t: Float) {
    val install=phase(t,3.1f,3.5f);val center=phase(t,6.6f,7f);val ready=phase(t,8f,10.7f)
    Column(Modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        CHeader("本地 AI")
        CCard {CText("共享中心",bold=true);CText("Photerest AI Hub",size=17,bold=true);CText("共享一份模型 · 索引各自保存",muted=true)}
        CCard {CText("组件准备",bold=true);CText("选择本机已有的 AI Hub 安装包",muted=true);CButton("选择本地 APK",Modifier.guideTarget("classic-pick-apk"))}
        CCard {CText("模型准备",bold=true);CButton("打开模型中心",Modifier.guideTarget("classic-open-hub"))}
    }
    if(install>0f && center<1f)Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.4f*install)),contentAlignment=Alignment.Center) {
        CCard(Modifier.padding(24.dp).graphicsLayer {alpha=install*(1f-center);scaleX=.94f+.06f*install;scaleY=scaleX}) {
            CText("系统安装确认 · 演示",bold=true);CText("Photerest AI Hub",size=18,bold=true);CText("实际安装需本人在系统中确认。",muted=true)
            CButton("确认安装",Modifier.guideTarget("classic-install"))
        }
    }
    if(center>0f)Column(Modifier.fillMaxSize().graphicsLayer {alpha=center;translationX=30.dp.toPx()*(1f-center)}.background(MaterialTheme.colorScheme.surface).padding(14.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        CHeader("Photerest AI Hub");FiIcon(Modifier.size(58.dp));CText("一份模型，共同使用",size=22,bold=true)
        CCard {CText(if(ready>=1f)"模型已就绪" else "下载或导入模型 · 演示",bold=true);LinearProgressIndicator(progress={ready},modifier=Modifier.fillMaxWidth(),color=MaterialTheme.colorScheme.onSurface);CText(if(ready>=1f)"经典版与 Alpha 直接复用" else "模型准备过程已缩短",muted=true)}
        CText("回到经典版，选择照片范围并分析。",muted=true)
    }
    CTouch(t,2.1f,.5f,.55f,label="选择",target="classic-pick-apk")
    if(t>3.5f)CTouch(t,5.3f,.5f,.6f,label="系统确认",target="classic-install")
}

@Composable private fun ClassicEntry(t: Float) {
    val open=phase(t,2f,2.36f)
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        CHeader("Photerest",back=false);CText("全部    旅行与日常",bold=true)
        CPhotoGrid(Modifier.fillMaxWidth().weight(1f).padding(top=10.dp))
        ClassicGuideNav(pressure=phase(t,1.9f,1.98f)*(1f-phase(t,2.05f,2.2f)))
    }
    if(open>0f)Column(Modifier.fillMaxSize().graphicsLayer {alpha=open;translationX=30.dp.toPx()*(1f-open)}.background(MaterialTheme.colorScheme.surface).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        CHeader("搜索");CSearchField("先分析照片，再输入搜索")
        CCard {CText("本地 AI",bold=true);CText("模型已连接 · 共享中心",muted=true);CText("选择分析范围",size=17,bold=true);CButton("分析 6 张照片")}
        CText("普通点击进入完整搜索页",muted=true);Spacer(Modifier.weight(1f));ClassicGuideNav(selectedSearch=true,selectedHome=false)
    }
    CTouch(t,2f,.5f,.87f,label="轻点",target="classic-search")
}

@Composable private fun ClassicAlbum(t: Float) {
    val picker=phase(t,1.9f,2.25f)*(1f-phase(t,4.3f,4.6f));val progress=phase(t,6.6f,9.6f)
    Column(Modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
        CHeader("搜索");CSearchField(if(progress>=1f)"搜索照片，例如：海边、猫" else "先分析照片，再输入搜索")
        CCard {
            Row(verticalAlignment=Alignment.CenterVertically) {Photo(0,Modifier.size(43.dp));CText(if(t<4.3f)"全部照片" else "旅行与日常",Modifier.weight(1f).padding(start=9.dp),bold=true);CText("更换",Modifier.guideTarget("classic-range"),bold=true)}
            CText("6 张照片 · 已授权",muted=true)
            if(t<6.6f)CButton("分析 6 张照片",Modifier.guideTarget("classic-analyze")) else {LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth(),color=MaterialTheme.colorScheme.onSurface);CText(if(progress>=1f)"分析完成，可以搜索" else "正在分析 ${(6*progress).toInt()} / 6",bold=true)}
        }
        CText("首次分析需要等待，过程已缩短。",muted=true)
    }
    if(picker>0f)Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.25f*picker))) {
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().graphicsLayer {translationY=150.dp.toPx()*(1f-picker)}.background(MaterialTheme.colorScheme.surfaceContainer,RoundedCornerShape(topStart=24.dp,topEnd=24.dp)).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            CText("选择分析范围",size=21,bold=true);CText("全部照片",muted=true)
            Row(Modifier.guideTarget("classic-range-choice"),verticalAlignment=Alignment.CenterVertically) {Photo(0,Modifier.size(42.dp));CText("旅行与日常",Modifier.padding(start=10.dp),bold=true)}
            CText("只读取已授权的照片",muted=true)
        }
    }
    CTouch(t,1.9f,.88f,.42f,label="更换",target="classic-range")
    if(t>2.25f)CTouch(t,4.3f,.5f,.8f,label="选择相册",target="classic-range-choice")
    if(t>4.6f)CTouch(t,6.6f,.5f,.6f,label="分析",target="classic-analyze")
}

@Composable private fun ClassicQuery(t: Float) {
    val query=guideQuery(t,2f,3.7f);val results=phase(t,4.3f,4.65f)
    val keyboard=phase(t,1.4f,1.7f)*(1f-phase(t,4.3f,4.6f))
    Column(Modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
        CHeader("搜索");CSearchField(if(query.isEmpty())"搜索照片，例如：海边、猫" else "$query│",Modifier.guideTarget("classic-query"))
        CText("旅行与日常 · 已分析 6 张",muted=true)
        if(results>0f) {
            CText("找到 2 张相关照片",bold=true)
            Row(Modifier.weight(1f).fillMaxWidth().graphicsLayer {alpha=results;translationY=14.dp.toPx()*(1f-results)},horizontalArrangement=Arrangement.spacedBy(6.dp)) {Photo(0,Modifier.weight(1f).fillMaxHeight());Photo(3,Modifier.weight(1f).fillMaxHeight())}
        } else {CText("描述你记得的画面，停顿片刻自动搜索。",muted=true);Spacer(Modifier.weight(1f))}
        GuideKeyboard(keyboard,t,2f,3.7f)
    }
    CTouch(t,1.9f,.5f,.22f,label="输入海边",target="classic-query")
}

@Composable private fun ClassicBrowse(effects: EffectPreferences,backdrop: LabBackdrop?,pressure: Float=0f) {
    val c=MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().recordLabBackdrop(backdrop,c.surface){0}.padding(12.dp)) {
        CHeader("Photerest",back=false)
        Row(Modifier.fillMaxWidth().padding(bottom=10.dp),horizontalArrangement=Arrangement.spacedBy(18.dp)) {
            CText("全部",muted=true);Column {CText("旅行与日常",bold=true);Box(Modifier.padding(top=4.dp).width(80.dp).height(2.dp).background(c.onSurface))}
        }
        CPhotoGrid(Modifier.fillMaxWidth().weight(1f))
        ClassicGuideNav(pressure=pressure)
    }
}

/** Same glass, pill outline, flow renderer and timing constants as the hands-on playground. */
@Composable private fun BoxScope.ClassicQuickPanel(open: Float,t: Float,effects: EffectPreferences,backdrop: LabBackdrop?,keyboard: Float=0f,source: Boolean=false) {
    if(open<=0f)return
    val c=MaterialTheme.colorScheme
    val typed=guideQuery(t,4f,5.4f)
    val results=phase(t,5.8f,6.1f)
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.3f*open)))
    Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(10.dp).graphicsLayer {alpha=open;translationY=48.dp.toPx()*(1f-open)},verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Column(Modifier.fillMaxWidth().labGlass(backdrop,effects,c.surfaceContainer,c.surface,false,forceClassic=true).padding(12.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
            CText("旅行与日常",bold=true)
            if(results==0f) {CText("想找哪一张？",size=17,bold=true);CText("海边      猫      夜景",muted=true)}
            else {
                CText("找到 2 张",bold=true)
                Row(Modifier.fillMaxWidth().height(101.dp).graphicsLayer {alpha=results;translationY=10.dp.toPx()*(1f-results)},horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    Photo(0,Modifier.weight(1f).fillMaxHeight().then(if(source)Modifier.guideTarget("classic-result-source") else Modifier))
                    Photo(3,Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        Box(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().guideTarget("quick-query").labGlass(backdrop,effects,c.surfaceContainer,c.surface,true,forceClassic=true).padding(horizontal=8.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
                FiIcon(Modifier.size(31.dp))
                CText(if(typed.isEmpty())"搜索这个相册里的照片" else "$typed│",Modifier.weight(1f).padding(horizontal=8.dp),size=13,muted=typed.isEmpty())
                ActualIcon("close",false,Modifier.size(26.dp).guideTarget("classic-close-quick"))
            }
            InputGlow(t,open,Modifier.matchParentSize())
        }
        GuideKeyboard(keyboard,t,4f,5.4f)
    }
}

@Composable private fun ClassicShortcut(t: Float,static: Boolean,effects: EffectPreferences) {
    val cue=CLASSIC_HOLD_START_SECONDS+HOLD_MILLIS/1000f
    val finish=cue+FLOW_MILLIS/1000f
    val open=phase(t,finish,finish+PANEL_MILLIS/1000f)
    val pressure=phase(t,2f,2.085f)*(1f-phase(t,2.95f,3.1f))
    val source=rememberLabBackdrop(open>0f)
    Box(Modifier.fillMaxSize()) {
        ClassicBrowse(effects,source,pressure)
        ClassicQuickPanel(open,t,effects,source,keyboard=phase(t,3.05f,3.3f)*(1f-phase(t,5.45f,5.75f)))
        val flow=((t-cue)/(FLOW_MILLIS/1000f)).coerceIn(0f,1f)
        if(!static && t>=cue)RainbowAura(if(open==1f).55f else phase(t,cue,cue+.04f),t,
            ((t-finish)/1.15f).coerceIn(0f,1f),pressure,Modifier.matchParentSize(),flow)
        if(!static)ClassicHoldFinger(t)
    }
}

@Composable private fun ClassicHoldFinger(t: Float) {
    val targets=LocalTargets.current
    val at=targets.rects["classic-search"]?.center?.minus(targets.origin)
    val move=phase(t,.8f,2f)
    val fade=phase(t,.8f,1.05f)*(1f-phase(t,2.95f,3.1f))
    Canvas(Modifier.fillMaxSize()) {
        if(at!=null && fade>0f) {
            val from=Offset(size.width*.85f,size.height*.65f)
            val point=from+(at-from)*move
            drawCircle(Color.White.copy(alpha=.18f*fade),21.dp.toPx(),point)
            drawCircle(Color.Black.copy(alpha=.25f*fade),11.dp.toPx(),point+Offset(0f,2.dp.toPx()))
            drawCircle(Color.White.copy(alpha=.9f*fade),10.dp.toPx(),point)
        }
    }
}

@Composable private fun ClassicResult(t: Float,effects: EffectPreferences) {
    val opening=phase(t,1.4f,1.76f)
    val returning=phase(t,6.2f,6.5f)
    val p=opening*(1f-returning)
    val c=MaterialTheme.colorScheme
    val targets=LocalTargets.current
    val density=LocalDensity.current
    val backdrop=rememberLabBackdrop(true)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val pageWidth=maxWidth;val pageHeight=maxHeight
        ClassicBrowse(effects,backdrop)
        ClassicQuickPanel(1f,8f,effects,backdrop,source=true)
        // Keep the stationary source underneath. Only this overlay moves; no global hiding by ID.
        val rect=targets.rects["classic-result-source"]?.translate(-targets.origin)
        if(t>=1.4f && t<6.5f && rect!=null) {
            Box(Modifier.fillMaxSize().background(c.surface.copy(alpha=p)))
            val x=with(density){rect.left.toDp()};val y=with(density){rect.top.toDp()}
            val w=with(density){rect.width.toDp()};val h=with(density){rect.height.toDp()}
            Photo(0,Modifier.offset(x=x*(1f-p),y=y*(1f-p)).width(w*(1f-p)+pageWidth*p).height(h*(1f-p)+pageHeight*p).testTag("classic-flight"))
            Box(Modifier.padding(13.dp).graphicsLayer {alpha=p}.guideTarget("classic-detail-back")) {ActualIcon("back",false,Modifier.size(25.dp))}
        }
        CTouch(t,1.4f,.27f,.65f,label="打开照片",target="classic-result-source")
        if(t>2f && t<7.5f)CTouch(t,6.2f,.08f,.08f,label="返回",target="classic-detail-back")
    }
}

@Composable private fun ClassicExit(t: Float,effects: EffectPreferences) {
    val open=1f-phase(t,4.2f,4.44f)
    val keyboard=1f-phase(t,1.7f,1.94f)
    val backdrop=rememberLabBackdrop(open>0f)
    Box(Modifier.fillMaxSize()) {
        ClassicBrowse(effects,backdrop)
        ClassicQuickPanel(open,8f,effects,backdrop,keyboard)
        if(open>0f)CTouch(t,4.2f,.9f,.82f,label="关闭",target="classic-close-quick")
        if(t>5.2f)Box(Modifier.align(Alignment.TopCenter).padding(top=62.dp).background(MaterialTheme.colorScheme.surfaceContainer,CircleShape).padding(horizontal=13.dp,vertical=8.dp).graphicsLayer {alpha=phase(t,5.2f,5.55f)}) {
            CText("继续浏览「旅行与日常」",bold=true)
        }
    }
}
