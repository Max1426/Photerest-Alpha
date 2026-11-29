package com.photerest.app.guide
import com.photerest.app.R

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.*

private fun flowTrack(width: Float,height: Float,radius: Float,inset: Float,dent: Float,left: Boolean): Path {
    val x=if(left)inset else width-inset
    val sign=if(left)1f else -1f
    val bottom=height-inset
    val r=radius.coerceAtMost(min(width,height)/2f)
    return Path().apply {
        moveTo(width/2f,bottom-dent)
        quadraticBezierTo(width/2f-sign*width*.12f,bottom-dent,x+sign*r,bottom)
        quadraticBezierTo(x,bottom,x,bottom-r)
        lineTo(x,inset+r);quadraticBezierTo(x,inset,x+sign*r,inset)
        lineTo(width/2f,inset)
    }
}
private val FastFlow=androidx.compose.animation.core.CubicBezierEasing(.35f,0f,.2f,1f)
private fun DrawScope.drawFlow(strength: Float,clock: Float,flow: Float,press: Float,softFallback: Boolean) {
    if(strength<=.001f)return
    val front=FastFlow.transform(flow.coerceIn(0f,1f))
    val colors=(0..12).map {Color.hsv((it*30f+clock*32f)%360f,.75f,1f)}
    listOf(true,false).forEach {left ->
        val path=flowTrack(size.width,size.height,34.dp.toPx(),3.dp.toPx(),6.dp.toPx()*press,left)
        val measure=PathMeasure().apply {setPath(path,false)}
        if(softFallback) {
            repeat(90) {i ->
                val u=i/89f
                if(u<=front) {
                    val age=(front-u).coerceAtLeast(0f)
                    val alpha=(.025f+.07f*exp(-age*13))*strength
                    val at=measure.getPosition(measure.length*u)
                    val color=Color.hsv(((if(left)210f else 10f)+u*220f+clock*32f)%360f,.75f,1f,alpha)
                    drawCircle(Brush.radialGradient(listOf(color,Color.Transparent),at,30.dp.toPx()),30.dp.toPx(),at)
                }
            }
        } else {
            val revealed=Path()
            if(front>0f)measure.getSegment(0f,measure.length*front,revealed,true)
            drawPath(revealed,Brush.sweepGradient(colors,Offset(size.width/2,size.height/2)),alpha=.65f*strength,style=Stroke(20.dp.toPx()))
        }
        val head=measure.getPosition(measure.length*front)
        val headColor=if(left)Color(0xff9b79ff) else Color(0xffffab58)
        val fade=if(flow<.98f)1f else .4f
        drawCircle(Brush.radialGradient(listOf(headColor.copy(alpha=.22f*strength*fade),Color.Transparent),head,42.dp.toPx()),42.dp.toPx(),head)
    }
    val merge=((flow-.82f)/.18f).coerceIn(0f,1f)
    if(merge>0f) {
        val at=Offset(size.width/2,4.dp.toPx())
        drawCircle(Brush.radialGradient(listOf(Color(0xffffc8ee).copy(alpha=.16f*strength*merge),Color.Transparent),at,84.dp.toPx()),84.dp.toPx(),at)
    }
}
/** Only diffuse light. No crisp perimeter stroke, including the old-Android fallback. */
@Composable
internal fun RainbowAura(strength: Float,clock: Float,burst: Float,press: Float,modifier: Modifier,flow: Float=1f) {
    Box(modifier) {
        if(Build.VERSION.SDK_INT>=31) Canvas(Modifier.matchParentSize().graphicsLayer {
            renderEffect=BlurEffect(13.dp.toPx(),13.dp.toPx(),TileMode.Decal)
        }) {drawFlow(strength,clock,flow,press,false)}
        else Canvas(Modifier.matchParentSize()) {drawFlow(strength,clock,flow,press,true)}
        Canvas(Modifier.matchParentSize()) {
            if(burst>0f && burst<1f) repeat(96) {index ->
                val edge=index/24;val f=(index%24+.5f)/24f
                val delay=(index%7)*.013f
                val p=((burst-delay)/(1f-delay)).coerceIn(0f,1f)
                val travel=(14f+((index*19)%54))*density*(1f-(1f-p).pow(3))
                val tangent=sin(index*2.3f)*12f*density*p
                val point=when(edge) {
                    0 -> Offset(size.width*f+tangent,travel)
                    1 -> Offset(size.width-travel,size.height*f+tangent)
                    2 -> Offset(size.width*(1f-f)+tangent,size.height-travel)
                    else -> Offset(travel,size.height*(1f-f)+tangent)
                }
                val alpha=(sin(PI*p).toFloat()*(1f-p)*.8f).coerceIn(0f,1f)
                drawCircle(Color.hsv((index*11f+clock*30f)%360f,.5f,1f,alpha),(.8f+(index%4)*.33f)*density,point)
            }
        }
    }
}
@Composable
internal fun InputGlow(clock: Float,strength: Float,modifier: Modifier) {
    val glow=if(Build.VERSION.SDK_INT>=31)modifier.graphicsLayer {renderEffect=BlurEffect(8.dp.toPx(),8.dp.toPx(),TileMode.Decal)} else modifier
    Canvas(glow) {
        val outline=SearchInputShape.createOutline(size,layoutDirection,this)
        val path=Path().apply {when(outline) {
            is Outline.Rounded -> addRoundRect(outline.roundRect)
            is Outline.Rectangle -> addRect(outline.rect)
            is Outline.Generic -> addPath(outline.path)
        }}
        if(Build.VERSION.SDK_INT>=31) {
            val colors=(0..8).map {Color.hsv((it*45f+clock*32f)%360f,.7f,1f)}
            drawPath(path,Brush.sweepGradient(colors),alpha=.7f*strength,style=Stroke(8.dp.toPx()))
        } else {
            val measure=PathMeasure().apply {setPath(path,true)}
            repeat(60) {i ->
                val point=measure.getPosition(measure.length*i/60)
                val color=Color.hsv((i*6f+clock*32f)%360f,.7f,1f,.045f*strength)
                drawCircle(Brush.radialGradient(listOf(color,Color.Transparent),point,17.dp.toPx()),17.dp.toPx(),point)
            }
        }
    }
}
