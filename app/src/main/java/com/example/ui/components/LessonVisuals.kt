package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LessonVisualMotif
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class MotifPalette(
    val start: Color,
    val end: Color,
    val accent: Color
)

fun motifPaletteFor(motif: LessonVisualMotif): MotifPalette = when (motif) {
    LessonVisualMotif.COSMOS_CREATOR -> MotifPalette(Color(0xFF3E261A), Color(0xFF1D132B), Color(0xFFF3C669))
    LessonVisualMotif.MOUNTAIN_SPRING -> MotifPalette(Color(0xFF1F3B3A), Color(0xFF2E1E16), Color(0xFF7FDAD3))
    LessonVisualMotif.ROYAL_ADVISOR -> MotifPalette(Color(0xFF4A2C1B), Color(0xFF28180F), Color(0xFFE7BA73))
    LessonVisualMotif.TRUTH_LANTERN -> MotifPalette(Color(0xFF45241D), Color(0xFF201312), Color(0xFFFFAA6B))
    LessonVisualMotif.JUSTICE_SCALES -> MotifPalette(Color(0xFF3F291A), Color(0xFF2B1C1E), Color(0xFFE8CA7A))
    LessonVisualMotif.MERCY_WING -> MotifPalette(Color(0xFF1C353C), Color(0xFF382419), Color(0xFF8BE2D6))
    LessonVisualMotif.HEART_COMPASS -> MotifPalette(Color(0xFF4D232A), Color(0xFF2A1814), Color(0xFFF2A4B0))
    LessonVisualMotif.YUSUF_MIRROR -> MotifPalette(Color(0xFF3C2D17), Color(0xFF1F2B2A), Color(0xFFF7D58B))
    LessonVisualMotif.CARAVAN_BATH -> MotifPalette(Color(0xFF47301F), Color(0xFF271B13), Color(0xFFDDBA84))
    LessonVisualMotif.BLUE_HORSE_EASEL -> MotifPalette(Color(0xFF1D334A), Color(0xFF342219), Color(0xFF83C5FF))
    LessonVisualMotif.ARVAND_WAVES -> MotifPalette(Color(0xFF143440), Color(0xFF251A14), Color(0xFF66D1E8))
    LessonVisualMotif.AZADEGAN_ROSE -> MotifPalette(Color(0xFF4F1F24), Color(0xFF2D1914), Color(0xFFFF8F99))
    LessonVisualMotif.ROSTAM_BOW -> MotifPalette(Color(0xFF4B2814), Color(0xFF24150D), Color(0xFFF0B45B))
    LessonVisualMotif.GORD_AFARID_FORTRESS -> MotifPalette(Color(0xFF3B2428), Color(0xFF20171C), Color(0xFFEFA582))
    LessonVisualMotif.PARROT_MIRROR -> MotifPalette(Color(0xFF1D3D2A), Color(0xFF332215), Color(0xFF86E09E))
    LessonVisualMotif.STORY_LANTERN -> MotifPalette(Color(0xFF3E2918), Color(0xFF1C171F), Color(0xFFE9BA6E))
    LessonVisualMotif.SOUTH_DAWN -> MotifPalette(Color(0xFF4D2B1B), Color(0xFF231722), Color(0xFFFFBC75))
    LessonVisualMotif.VAST_GAZE -> MotifPalette(Color(0xFF243447), Color(0xFF362115), Color(0xFF9DD0FA))
    LessonVisualMotif.DIVINE_PRAYER -> MotifPalette(Color(0xFF362216), Color(0xFF1A1424), Color(0xFFF5D47A))
}

@Composable
fun LessonMotifEmblem(
    motif: LessonVisualMotif,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val palette = motifPaletteFor(motif)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(palette.start, palette.end))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.4f
            val accent = palette.accent

            // Subtle Persian geometric diamond frame shared across motifs
            val framePath = Path().apply {
                moveTo(cx, 2f)
                lineTo(w - 2f, cy)
                lineTo(cx, h - 2f)
                lineTo(2f, cy)
                close()
            }
            drawPath(
                path = framePath,
                color = accent.copy(alpha = 0.28f),
                style = Stroke(width = 1.6f)
            )

            when (motif) {
                LessonVisualMotif.COSMOS_CREATOR,
                LessonVisualMotif.DIVINE_PRAYER -> {
                    // 8-point Shamseh star
                    for (i in 0 until 8) {
                        val angle = i * PI / 4.0
                        val ex = cx + (r * cos(angle)).toFloat()
                        val ey = cy + (r * sin(angle)).toFloat()
                        drawLine(accent, Offset(cx, cy), Offset(ex, ey), strokeWidth = 2.4f, cap = StrokeCap.Round)
                    }
                    drawCircle(accent, radius = r * 0.34f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                }
                LessonVisualMotif.MOUNTAIN_SPRING -> {
                    val mtn = Path().apply {
                        moveTo(w * 0.1f, h * 0.78f)
                        lineTo(w * 0.42f, h * 0.22f)
                        lineTo(w * 0.65f, h * 0.56f)
                        lineTo(w * 0.88f, h * 0.35f)
                    }
                    drawPath(mtn, accent, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
                    drawLine(accent.copy(alpha = 0.85f), Offset(w * 0.15f, h * 0.85f), Offset(w * 0.88f, h * 0.76f), strokeWidth = 3f, cap = StrokeCap.Round)
                }
                LessonVisualMotif.ROYAL_ADVISOR,
                LessonVisualMotif.STORY_LANTERN -> {
                    // Crown / Book scroll
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(w * 0.2f, h * 0.24f),
                        size = Size(w * 0.6f, h * 0.52f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 2.5f)
                    )
                    drawLine(accent, Offset(cx, h * 0.26f), Offset(cx, h * 0.74f), strokeWidth = 2f)
                    drawLine(accent, Offset(w * 0.3f, h * 0.44f), Offset(w * 0.44f, h * 0.44f), strokeWidth = 2f)
                    drawLine(accent, Offset(w * 0.56f, h * 0.55f), Offset(w * 0.7f, h * 0.55f), strokeWidth = 2f)
                }
                LessonVisualMotif.TRUTH_LANTERN,
                LessonVisualMotif.SOUTH_DAWN -> {
                    // Lantern / rising sun rays
                    drawCircle(accent, radius = r * 0.42f, center = Offset(cx, cy + h * 0.08f))
                    for (deg in listOf(-135, -90, -45, 0, 180)) {
                        val rad = deg * PI / 180.0
                        drawLine(
                            accent,
                            Offset(cx + (r * 0.58f * cos(rad)).toFloat(), cy + h * 0.08f + (r * 0.58f * sin(rad)).toFloat()),
                            Offset(cx + (r * 0.95f * cos(rad)).toFloat(), cy + h * 0.08f + (r * 0.95f * sin(rad)).toFloat()),
                            strokeWidth = 2.4f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                LessonVisualMotif.JUSTICE_SCALES -> {
                    drawLine(accent, Offset(cx, h * 0.18f), Offset(cx, h * 0.82f), strokeWidth = 2.5f)
                    drawLine(accent, Offset(w * 0.2f, h * 0.34f), Offset(w * 0.8f, h * 0.34f), strokeWidth = 2.5f)
                    drawArc(accent, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.14f, h * 0.52f), size = Size(w * 0.24f, h * 0.2f), style = Stroke(width = 2.2f))
                    drawArc(accent, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.62f, h * 0.52f), size = Size(w * 0.24f, h * 0.2f), style = Stroke(width = 2.2f))
                }
                LessonVisualMotif.MERCY_WING,
                LessonVisualMotif.HEART_COMPASS,
                LessonVisualMotif.AZADEGAN_ROSE -> {
                    // Petal / Wing curve
                    val p = Path().apply {
                        moveTo(w * 0.2f, h * 0.72f)
                        quadraticTo(cx, h * 0.14f, w * 0.82f, h * 0.32f)
                        quadraticTo(cx, h * 0.56f, w * 0.2f, h * 0.72f)
                    }
                    drawPath(p, accent, style = Stroke(width = 2.6f))
                    drawCircle(accent, radius = 3.5f, center = Offset(cx, cy))
                }
                LessonVisualMotif.YUSUF_MIRROR,
                LessonVisualMotif.PARROT_MIRROR,
                LessonVisualMotif.VAST_GAZE -> {
                    // Oval mirror & reflection gleam
                    drawOval(accent, topLeft = Offset(w * 0.26f, h * 0.18f), size = Size(w * 0.48f, h * 0.64f), style = Stroke(width = 2.6f))
                    drawLine(accent, Offset(w * 0.38f, h * 0.42f), Offset(w * 0.58f, h * 0.28f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                    drawCircle(accent, radius = 3.2f, center = Offset(cx, h * 0.6f))
                }
                LessonVisualMotif.CARAVAN_BATH,
                LessonVisualMotif.GORD_AFARID_FORTRESS -> {
                    // Dome & Fortress arch
                    val dome = Path().apply {
                        moveTo(w * 0.22f, h * 0.76f)
                        lineTo(w * 0.22f, h * 0.48f)
                        quadraticTo(cx, h * 0.14f, w * 0.78f, h * 0.48f)
                        lineTo(w * 0.78f, h * 0.76f)
                        close()
                    }
                    drawPath(dome, accent, style = Stroke(width = 2.6f))
                }
                LessonVisualMotif.BLUE_HORSE_EASEL,
                LessonVisualMotif.ROSTAM_BOW -> {
                    // Curved bow & arrow / brush stroke
                    drawArc(accent, startAngle = -75f, sweepAngle = 150f, useCenter = false, topLeft = Offset(w * 0.16f, h * 0.16f), size = Size(w * 0.48f, h * 0.68f), style = Stroke(width = 2.8f, cap = StrokeCap.Round))
                    drawLine(accent, Offset(w * 0.24f, cy), Offset(w * 0.84f, cy), strokeWidth = 2.4f, cap = StrokeCap.Round)
                }
                LessonVisualMotif.ARVAND_WAVES -> {
                    for (row in listOf(0.36f, 0.56f, 0.74f)) {
                        val wave = Path().apply {
                            moveTo(w * 0.14f, h * row)
                            quadraticTo(w * 0.32f, h * (row - 0.11f), cx, h * row)
                            quadraticTo(w * 0.68f, h * (row + 0.11f), w * 0.86f, h * row)
                        }
                        drawPath(wave, accent, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
                    }
                }
            }
        }
    }
}

enum class SectionBannerType(val drawableRes: Int) {
    HERO_LITERATURE(R.drawable.img_hero_persian_1796389172357),
    LITERARY_SCROLL(R.drawable.img_literary_scroll_1796389172249),
    EXAM_DESK(R.drawable.img_exam_desk_1796389172598)
}

@Composable
fun SectionHeroBanner(
    bannerType: SectionBannerType,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(id = bannerType.drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xDD1A100A),
                            Color(0xAA261810),
                            Color(0x441B120C)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFECCE)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE7D3B9)
            )
        }
    }
}
