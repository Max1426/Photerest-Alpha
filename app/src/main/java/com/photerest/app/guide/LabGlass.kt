package com.photerest.app.guide
import com.photerest.app.R

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import kotlin.math.ceil
import kotlin.math.min

// The input's fill, sampling clip and luminous silhouette share exactly this shape.
internal val SearchInputShape=RoundedCornerShape(50)
internal val ResultPanelShape=RoundedCornerShape(22.dp)

internal class LabBackdrop(val layer: GraphicsLayer) {
    var coordinates: LayoutCoordinates?=null
    var origin by mutableStateOf(Offset.Unspecified)
    var size by mutableStateOf(IntSize.Zero)
    var revision by mutableIntStateOf(0)
    fun changed()=Snapshot.withoutReadObservation {revision++}
}
@Composable internal fun rememberLabBackdrop(enabled: Boolean): LabBackdrop? {
    if(!enabled || Build.VERSION.SDK_INT<31 || !LocalView.current.isHardwareAccelerated)return null
    val layer=rememberGraphicsLayer()
    return remember(layer){LabBackdrop(layer)}
}
internal fun Modifier.recordLabBackdrop(source: LabBackdrop?,background: Color,scroll: ()->Any?): Modifier {
    if(source==null)return this
    return onGloballyPositioned {source.coordinates=it;source.origin=it.positionInRoot();source.size=it.size}.graphicsLayer().drawWithContent {
        scroll()
        source.layer.record {drawRect(background);this@drawWithContent.drawContent()}
        drawLayer(source.layer);source.changed()
    }
}
@Composable
internal fun Modifier.labGlass(source: LabBackdrop?,preferences: EffectPreferences,tint: Color,background: Color,input: Boolean,forceClassic: Boolean=false,cornerRadius: Dp=22.dp): Modifier {
    val shape=if(input)SearchInputShape else RoundedCornerShape(cornerRadius)
    val lens=remember {
        if(Build.VERSION.SDK_INT>=33)runCatching {newLiquidLens()}.getOrNull() else null
    }
    var failed by remember {mutableStateOf(false)}
    val liquid=(!preferences.alpha || forceClassic) && preferences.liquid && lens!=null && !failed && source!=null
    val radiusDp=(if(liquid)preferences.config.liquidBlur else preferences.config.blur).dp
    val mask=(preferences.config.mask ?: tint).copy(alpha=if(source==null)maxOf(.65f,preferences.config.concentration) else preferences.config.concentration)
    val clipped=clip(shape)
    if(source==null)return clipped.drawWithCache {onDrawBehind {drawRect(mask)}}
    val sampled=rememberGraphicsLayer()
    val blurred=rememberGraphicsLayer()
    var coordinates by remember {mutableStateOf<LayoutCoordinates?>(null)}
    return clipped.onGloballyPositioned {coordinates=it}.graphicsLayer().drawWithCache {
        val blurRadius=radiusDp.toPx()
        val displacement=if(liquid)preferences.config.refraction.dp.toPx() else 0f
        val inset=ceil(blurRadius*3+displacement+2).toInt()
        val padded=IntSize(ceil(size.width).toInt()+inset*2,ceil(size.height).toInt()+inset*2)
        val blur=BlurEffect(blurRadius,blurRadius,TileMode.Clamp)
        val corner=if(input)min(size.width,size.height)/2f else cornerRadius.toPx()
        onDrawBehind {
            source.revision
            val node=coordinates
            if(failed || node==null || !node.isAttached || source.origin==Offset.Unspecified || source.size==IntSize.Zero || size.width<=0f || size.height<=0f) {
                drawRect(tint.copy(alpha=.83f));return@onDrawBehind
            }
            try {
                // Resolve after ancestor transforms, including keyboard and panel entry translations.
                val relative=source.coordinates?.takeIf {it.isAttached}?.localPositionOf(node,Offset.Zero) ?: (node.positionInRoot()-source.origin)
                val limits=Rect(maxOf(.5f,inset-relative.x+.5f),maxOf(.5f,inset-relative.y+.5f),
                    minOf(padded.width-.5f,inset-relative.x+source.size.width-.5f),minOf(padded.height-.5f,inset-relative.y+source.size.height-.5f))
                val refraction=if(liquid && lens!=null && !limits.isEmpty)
                    lens.effect(size.width,size.height,inset.toFloat(),corner,displacement,limits,false).asComposeRenderEffect() else null
                val inputLayer=if(refraction!=null)blurred else sampled
                inputLayer.renderEffect=blur
                inputLayer.record(size=padded) {
                    drawRect(background)
                    translate(inset-relative.x,inset-relative.y){drawLayer(source.layer)}
                }
                if(refraction!=null) {
                    sampled.renderEffect=refraction
                    // Keep both stages padded; clipping between blur and refraction caused the old crisp-rim bug.
                    sampled.record(size=padded){drawLayer(blurred)}
                }
                translate(-inset.toFloat(),-inset.toFloat()){drawLayer(sampled)}
                if(preferences.config.brightness!=0f)drawRect((if(preferences.config.brightness>0f)Color.White else Color.Black).copy(alpha=kotlin.math.abs(preferences.config.brightness)))
                drawRect(mask)
            } catch(_: Exception) {
                failed=true;drawRect(tint.copy(alpha=.83f))
            }
        }
    }
}
