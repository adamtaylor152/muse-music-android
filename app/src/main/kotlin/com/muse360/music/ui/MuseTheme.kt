package com.muse360.music.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

object MuseColors {
    // Tri-Media Lens brand spectrum (matching Muse 360)
    val BrandCyan = Color(0xFF64D2FF)
    val BrandIndigo = Color(0xFF7D7AFF)
    val BrandViolet = Color(0xFFBF5AF2)
    val Brand = BrandIndigo

    val BrandGradient = Brush.linearGradient(
        colors = listOf(BrandCyan, BrandIndigo, BrandViolet),
    )

    val BrandGradientHorizontal = Brush.horizontalGradient(
        colors = listOf(BrandCyan, BrandIndigo, BrandViolet),
    )

    // 3-tier cool obsidian surface ladder
    val Background = Color(0xFF050509)
    val Surface = Color(0xFF0C0C14)
    val SurfaceElevated = Color(0xFF13131F)
    val SurfaceHighlight = Color(0xFF1B1B2B)

    val PrimaryText = Color(0xFFF5F5F7)
    val SecondaryText = Color(0xFF9C9CA8)
    val Hairline = Color.White.copy(alpha = 0.10f)
    val HairlineStrong = Color.White.copy(alpha = 0.18f)

    // Semantic audio & status colors
    val HiResGold = Color(0xFFFFD60A)
    val SweetFadeCyan = BrandCyan
    val ConnectedGreen = Color(0xFF30D158)
    val DangerRed = Color(0xFFFF453A)

    private val accents = listOf(
        BrandViolet,
        BrandIndigo,
        BrandCyan,
        Color(0xFFA855F7),
        Color(0xFF6366F1),
        Color(0xFF38BDF8),
        Color(0xFFEC4899),
    )

    fun accentFor(seed: String): Color = accents[abs(seed.hashCode()) % accents.size]

    fun formatClock(seconds: Double): String {
        val total = seconds.toInt().coerceAtLeast(0)
        val m = total / 60
        val s = total % 60
        return "%d:%02d".format(m, s)
    }
}

private val MuseDarkScheme = darkColorScheme(
    primary = MuseColors.BrandIndigo,
    onPrimary = Color.White,
    primaryContainer = MuseColors.BrandIndigo.copy(alpha = 0.24f),
    onPrimaryContainer = MuseColors.PrimaryText,
    secondary = MuseColors.BrandCyan,
    onSecondary = Color(0xFF050509),
    secondaryContainer = MuseColors.SurfaceHighlight,
    onSecondaryContainer = MuseColors.PrimaryText,
    tertiary = MuseColors.BrandViolet,
    background = MuseColors.Background,
    onBackground = MuseColors.PrimaryText,
    surface = MuseColors.Surface,
    onSurface = MuseColors.PrimaryText,
    surfaceVariant = MuseColors.SurfaceElevated,
    onSurfaceVariant = MuseColors.SecondaryText,
    outline = MuseColors.HairlineStrong,
    outlineVariant = MuseColors.Hairline,
)

@Composable
fun MuseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MuseDarkScheme, content = content)
}

/** Official Muse 360 Tri-Media Lens mark (Cyan / Indigo / Violet arcs around a rounded play core). */
@Composable
fun MuseLogoMark(
    size: Dp = 28.dp,
    showTileBackground: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tileShape = RoundedCornerShape(size * 0.23f)
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (showTileBackground) {
                    Modifier
                        .clip(tileShape)
                        .background(Color(0xFF08080E))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), tileShape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(if (showTileBackground) size * 0.88f else size),
        ) {
            val s = this.size.minDimension / 96f
            val center = Offset(48f * s, 48f * s)

            // Subtle inner orbital ring
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = 22f * s,
                center = center,
                style = Stroke(width = (2.4f * s).coerceAtLeast(1f)),
            )

            // 3 Tri-Media arcs (exact geometry matching apps/web/public/icon.svg)
            val arcTopLeft = Offset((48f - 33f) * s, (48f - 33f) * s)
            val arcSize = Size(66f * s, 66f * s)
            val arcStroke = Stroke(width = (6.2f * s).coerceAtLeast(1.8f), cap = StrokeCap.Round)

            fun deg(x: Double, y: Double): Float = (atan2(y - 48.0, x - 48.0) * 180.0 / PI).toFloat()
            fun sweep(start: Float, end: Float): Float {
                val raw = end - start
                return if (raw >= 0f) raw else raw + 360f
            }

            val arcs = listOf(
                Triple(deg(24.26, 25.08), deg(71.74, 25.08), MuseColors.BrandCyan),
                Triple(deg(79.72, 38.90), deg(55.98, 80.02), MuseColors.BrandIndigo),
                Triple(deg(40.02, 80.02), deg(16.28, 38.90), MuseColors.BrandViolet),
            )
            arcs.forEach { (startDeg, endDeg, color) ->
                drawArc(
                    color = color,
                    startAngle = startDeg,
                    sweepAngle = sweep(startDeg, endDeg),
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = arcStroke,
                )
            }

            // Rounded play triangle core
            val tri = Path().apply {
                moveTo(41.5f * s, 36.8f * s)
                cubicTo(41.5f * s, 34.8f * s, 43.7f * s, 33.6f * s, 45.4f * s, 34.7f * s)
                lineTo(62.6f * s, 45.9f * s)
                cubicTo(64.1f * s, 46.9f * s, 64.1f * s, 49.1f * s, 62.6f * s, 50.1f * s)
                lineTo(45.4f * s, 61.3f * s)
                cubicTo(43.7f * s, 62.4f * s, 41.5f * s, 61.2f * s, 41.5f * s, 59.2f * s)
                close()
            }
            drawPath(path = tri, color = MuseColors.PrimaryText)
        }
    }
}

@Composable
fun MuseBrandLockup(
    iconSize: Dp = 26.dp,
    fontSize: TextUnit = 20.sp,
    showIcon: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showIcon) {
            MuseLogoMark(size = iconSize)
        }
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = MuseColors.PrimaryText, fontWeight = FontWeight.Bold)) {
                    append("muse ")
                }
                withStyle(SpanStyle(brush = MuseColors.BrandGradientHorizontal, fontWeight = FontWeight.SemiBold)) {
                    append("music")
                }
            },
            fontSize = fontSize,
            letterSpacing = (-0.4).sp,
        )
    }
}

@Composable
fun MusePrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(MuseColors.BrandGradient)
            .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
    }
}

@Composable
fun ArtworkBox(
    url: String?,
    seed: String,
    size: Dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val accent = MuseColors.accentFor(seed)
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(accent.copy(alpha = 0.62f), MuseColors.SurfaceElevated)),
            )
            .border(0.75.dp, Color.White.copy(alpha = 0.10f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.68f),
            modifier = Modifier.size(size * 0.38f),
        )
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
fun QualityBadgePill(
    text: String,
    isHiRes: Boolean = false,
    isLossless: Boolean = false,
    isConnected: Boolean = false,
) {
    val fg = when {
        isHiRes -> MuseColors.HiResGold
        isConnected -> MuseColors.ConnectedGreen
        isLossless -> MuseColors.BrandCyan
        else -> MuseColors.SecondaryText
    }
    val shape = RoundedCornerShape(99.dp)
    Text(
        text = text,
        color = fg,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(shape)
            .background(fg.copy(alpha = 0.14f))
            .border(0.75.dp, fg.copy(alpha = 0.28f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
