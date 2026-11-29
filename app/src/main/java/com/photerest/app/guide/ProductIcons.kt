package com.photerest.app.guide
import com.photerest.app.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
// Classic 2.5.0 Symbol copied without changing paths, search artwork or stroke metrics.
enum class ProductGlyph { HOME, PLUS, BACK, SHARE, BOOKMARK, MORE, SEARCH, CLOSE, FOLDER, USER, CHECK, TRASH, EDIT, INFO, SETTINGS, IMAGE_UP }

@Composable
private fun ClassicProductSymbol(glyph: ProductGlyph, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface, filled: Boolean = false, homeDetailColor: Color = Color.Unspecified) {
    if (glyph == ProductGlyph.SEARCH) {
        // Idle shows the rosette; the magnifier appears inside it only while search is open.
        Box(modifier.size(26.dp), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.guide_classic_ic_search_flower),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                tint = color,
            )
            if (filled) {
                Canvas(Modifier.fillMaxSize()) {
                    val k = size.minDimension / 24f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val stroke = 0.8f * k
                    val diagonal = 0.70710678f
                    drawCircle(color, 3.6f * k, center, style = Stroke(stroke))
                    drawLine(
                        color,
                        Offset(center.x + 3.6f * diagonal * k, center.y + 3.6f * diagonal * k),
                        Offset(center.x + 5.3f * diagonal * k, center.y + 5.3f * diagonal * k),
                        stroke,
                        StrokeCap.Round,
                    )
                }
            }
        }
        return
    }
    if (glyph == ProductGlyph.SETTINGS || glyph == ProductGlyph.IMAGE_UP) {
        val drawable = if (glyph == ProductGlyph.SETTINGS) R.drawable.guide_classic_ic_settings else R.drawable.guide_classic_ic_image_up
        Icon(painterResource(drawable), contentDescription = null, modifier = modifier.size(26.dp), tint = color)
        return
    }
    val homeDetail = MaterialTheme.colorScheme.background
    Canvas(modifier.size(26.dp)) {
        val k = size.minDimension / 24f
        fun p(x: Float, y: Float) = Offset(x * k, y * k)
        fun line(x: Float, y: Float, x2: Float, y2: Float) = drawLine(color, p(x, y), p(x2, y2), 1.8f * k, StrokeCap.Round)
        fun path(vararg points: Pair<Float, Float>, close: Boolean = false) {
            val shape = Path().apply {
                moveTo(points[0].first * k, points[0].second * k)
                points.drop(1).forEach { lineTo(it.first * k, it.second * k) }
                if (close) close()
            }
            if (filled) drawPath(shape, color) else drawPath(shape, color, style = Stroke(1.8f * k, cap = StrokeCap.Round))
        }
        when (glyph) {
            ProductGlyph.PLUS -> { line(12f, 3f, 12f, 21f); line(3f, 12f, 21f, 12f) }
            ProductGlyph.BACK -> path(15f to 3f, 6f to 12f, 15f to 21f)
            ProductGlyph.CLOSE -> { line(5f, 5f, 19f, 19f); line(19f, 5f, 5f, 19f) }
            ProductGlyph.MORE -> listOf(4f, 12f, 20f).forEach { drawCircle(color, 1.65f * k, p(it, 12f)) }
            ProductGlyph.SEARCH -> Unit // Rendered by the rosette branch above.
            ProductGlyph.HOME -> {
                path(3f to 10f, 12f to 2f, 21f to 10f, 21f to 21f, 3f to 21f, close = true)
                if (filled) drawArc(if (homeDetailColor == Color.Unspecified) homeDetail else homeDetailColor, 25f, 130f, false, topLeft = p(8f, 12f), size = androidx.compose.ui.geometry.Size(8f * k, 5f * k), style = Stroke(1.7f * k))
            }
            ProductGlyph.BOOKMARK -> path(6f to 3f, 18f to 3f, 18f to 22f, 12f to 17f, 6f to 22f, close = true)
            ProductGlyph.SHARE -> {
                line(7f, 11f, 17f, 5f); line(7f, 13f, 17f, 19f)
                listOf(p(5f, 12f), p(19f, 4f), p(19f, 20f)).forEach { drawCircle(color, 2.7f * k, it, style = Stroke(1.8f * k)) }
            }
            ProductGlyph.FOLDER -> path(2f to 6f, 9f to 6f, 11f to 9f, 22f to 9f, 22f to 21f, 2f to 21f, close = true)
            ProductGlyph.USER -> {
                drawCircle(color, 4f * k, p(12f, 7f), style = Stroke(1.8f * k))
                drawArc(color, 180f, 180f, false, topLeft = p(3f, 13f), size = androidx.compose.ui.geometry.Size(18f * k, 15f * k), style = Stroke(1.8f * k))
            }
            ProductGlyph.CHECK -> path(4f to 12f, 9f to 17f, 20f to 6f)
            ProductGlyph.TRASH -> {
                line(4f, 6f, 20f, 6f); line(9f, 3f, 15f, 3f)
                path(6f to 6f, 7f to 21f, 17f to 21f, 18f to 6f)
                line(10f, 10f, 10f, 17f); line(14f, 10f, 14f, 17f)
            }
            ProductGlyph.EDIT -> { path(4f to 16f, 17f to 3f, 21f to 7f, 8f to 20f, 3f to 21f, 4f to 16f); line(14f, 6f, 18f, 10f) }
            ProductGlyph.SETTINGS, ProductGlyph.IMAGE_UP -> Unit // Rendered by the vector above.
            ProductGlyph.INFO -> {
                drawCircle(color, 9f * k, p(12f, 12f), style = Stroke(1.8f * k))
                line(12f, 11f, 12f, 17f); drawCircle(color, k, p(12f, 7f))
            }
        }
    }
}


@Composable internal fun ActualIcon(kind: String,alpha: Boolean,modifier: Modifier=Modifier,selected: Boolean=false) {
    val glyph=when(kind) {
        "home" -> ProductGlyph.HOME;"search" -> ProductGlyph.SEARCH;"person" -> ProductGlyph.USER
        "settings" -> ProductGlyph.SETTINGS;"back" -> ProductGlyph.BACK;"close" -> ProductGlyph.CLOSE
        "share" -> ProductGlyph.SHARE;"open" -> ProductGlyph.IMAGE_UP;"bookmark" -> ProductGlyph.BOOKMARK
        "edit" -> ProductGlyph.EDIT;"plus" -> ProductGlyph.PLUS;"check" -> ProductGlyph.CHECK;"folder" -> ProductGlyph.FOLDER
        else -> ProductGlyph.MORE
    }
    if(!alpha) {ClassicProductSymbol(glyph,modifier,filled=selected);return}
    val resource=when(glyph) {
        ProductGlyph.HOME -> R.drawable.guide_ic_material_home
        ProductGlyph.PLUS -> R.drawable.guide_ic_material_add
        ProductGlyph.BACK -> R.drawable.guide_ic_material_arrow_back
        ProductGlyph.SHARE -> R.drawable.guide_ic_material_share
        ProductGlyph.BOOKMARK -> R.drawable.guide_ic_material_bookmark
        ProductGlyph.MORE -> R.drawable.guide_ic_material_more_horiz
        ProductGlyph.CLOSE -> R.drawable.guide_ic_material_close
        ProductGlyph.FOLDER -> R.drawable.guide_ic_material_folder
        ProductGlyph.USER -> R.drawable.guide_ic_material_person
        ProductGlyph.CHECK -> R.drawable.guide_ic_material_check
        ProductGlyph.TRASH -> R.drawable.guide_ic_material_delete
        ProductGlyph.EDIT -> R.drawable.guide_ic_material_edit
        ProductGlyph.INFO -> R.drawable.guide_ic_material_info
        ProductGlyph.SETTINGS -> R.drawable.guide_ic_material_settings
        ProductGlyph.IMAGE_UP -> R.drawable.guide_ic_material_open_in_new
        ProductGlyph.SEARCH -> R.drawable.guide_ic_material_search
    }
    Icon(painterResource(resource),null,modifier.size(24.dp),tint=LocalContentColor.current)
}
