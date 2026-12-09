package com.pinboard.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LocalDark = compositionLocalOf { false }

/** Основной цвет интерфейса (текст, кнопки) - зависит от темы. */
val Ink: Color
    @Composable get() = if (LocalDark.current) Color(0xFFF1F1F6) else Color(0xFF2B2A33)

/** Цвет текста/иконок поверх Ink. */
val OnInk: Color
    @Composable get() = if (LocalDark.current) Color(0xFF1B1B24) else Color.White

/** Тёмные чернила для текста на бумажных листочках (листочки светлые в любой теме). */
val NoteInk = Color(0xFF2B2A33)

val NoteColors = listOf(
    Color(0xFFFFF1D0), // кремовый
    Color(0xFFFFF7A8), // светло-жёлтый
    Color(0xFFFFD5E1), // пастельно-розовый
    Color(0xFFCDE6FF), // светло-голубой
    Color(0xFFD2F0CF), // светло-зелёный
)
val PinColors = listOf(
    Color(0xFFE5484D), Color(0xFF3E7BFA), Color(0xFF2FB36B), Color(0xFFF2A83B), Color(0xFF9B5DE5)
)
val IntervalPresets = listOf(1, 5, 15, 30, 60, 120, 360, 720)

fun intervalLabel(m: Int): String = when {
    m < 60 -> "$m мин"
    m % 60 == 0 -> "${m / 60} ч"
    else -> "${m / 60} ч ${m % 60} мин"
}

fun plural(n: Int): String {
    val m100 = n % 100
    val m10 = n % 10
    return when {
        m100 in 11..14 -> "заметок"
        m10 == 1 -> "заметка"
        m10 in 2..4 -> "заметки"
        else -> "заметок"
    }
}

class Palette(val name: String, val light: List<Color>, val dark: List<Color>, val blobs: List<Color>)

val Palettes = listOf(
    Palette(
        "Пастель",
        listOf(Color(0xFFFFE5EC), Color(0xFFE7EAFF), Color(0xFFDDF5F0)),
        listOf(Color(0xFF1A1424), Color(0xFF141A2E), Color(0xFF10201F)),
        listOf(Color(0xFFFFA3C4), Color(0xFF9CC4FF), Color(0xFF9DE3CF))
    ),
    Palette(
        "Закат",
        listOf(Color(0xFFFFE9D6), Color(0xFFFFD9E3), Color(0xFFF3E1FF)),
        listOf(Color(0xFF24150F), Color(0xFF241120), Color(0xFF1B1230)),
        listOf(Color(0xFFFFB08A), Color(0xFFFF8FB1), Color(0xFFC79BFF))
    ),
    Palette(
        "Мята",
        listOf(Color(0xFFE1F7EA), Color(0xFFDDF1FF), Color(0xFFF0F9DC)),
        listOf(Color(0xFF0F1F18), Color(0xFF0F1D26), Color(0xFF1B2010)),
        listOf(Color(0xFF8FE3B5), Color(0xFF8CCBFF), Color(0xFFD5EC8A))
    ),
    Palette(
        "Лаванда",
        listOf(Color(0xFFEDE3FF), Color(0xFFE1E8FF), Color(0xFFFFE3F1)),
        listOf(Color(0xFF17122B), Color(0xFF121733), Color(0xFF261120)),
        listOf(Color(0xFFB79CFF), Color(0xFF8FA8FF), Color(0xFFFF9CCB))
    ),
)

/** Матовое стекло: полупрозрачная заливка, светлая кромка, мягкая тень. */
@Composable
fun Modifier.glass(shape: Shape, alpha: Float = 0.3f): Modifier {
    val dark = LocalDark.current
    val tint = if (dark) Color(0xFF34364A) else Color.White
    val e1 = if (dark) 0.22f else 0.85f
    val e2 = if (dark) 0.04f else 0.2f
    return this
        .shadow(8.dp, shape, ambientColor = Color(0x1F000000), spotColor = Color(0x26000000))
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    tint.copy((alpha + 0.12f).coerceIn(0f, 1f)),
                    tint.copy((alpha - 0.06f).coerceIn(0f, 1f))
                )
            )
        )
        .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(e1), Color.White.copy(e2))), shape)
}

@Composable
fun PinBoardTheme(dark: Boolean, content: @Composable () -> Unit) {
    val scheme = if (dark) {
        darkColorScheme(primary = Color(0xFFF1F1F6), onPrimary = Color(0xFF1B1B24), surface = Color(0xFF23242F))
    } else {
        lightColorScheme(primary = Color(0xFF2B2A33), onPrimary = Color.White, surface = Color.White)
    }
    CompositionLocalProvider(LocalDark provides dark) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

@Composable
fun GlassBackground(paletteIdx: Int) {
    val p = Palettes[paletteIdx.coerceIn(0, Palettes.lastIndex)]
    val dark = LocalDark.current
    val bg = if (dark) p.dark else p.light
    val a = if (dark) 0.40f else 0.67f
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(bg))
    ) {
        Box(
            Modifier
                .offset(x = (-70).dp, y = 60.dp)
                .size(260.dp)
                .blur(80.dp, BlurredEdgeTreatment.Unbounded)
                .background(p.blobs[0].copy(alpha = a), CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 80.dp, y = (-40).dp)
                .size(240.dp)
                .blur(80.dp, BlurredEdgeTreatment.Unbounded)
                .background(p.blobs[1].copy(alpha = a), CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = 20.dp, y = 80.dp)
                .size(280.dp)
                .blur(90.dp, BlurredEdgeTreatment.Unbounded)
                .background(p.blobs[2].copy(alpha = a), CircleShape)
        )
    }
}

/** Декоративная булавка, нарисованная векторно. */
@Composable
fun Pin(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(22.dp)) {
        val r = size.minDimension / 2f
        drawCircle(Color(0x33000000), radius = r * 0.92f, center = center + Offset(2.5f, 4f))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    androidx.compose.ui.graphics.lerp(color, Color.White, 0.45f),
                    color,
                    androidx.compose.ui.graphics.lerp(color, Color.Black, 0.35f)
                ),
                center = Offset(size.width * 0.38f, size.height * 0.35f),
                radius = r * 1.25f
            ),
            radius = r * 0.9f
        )
        drawCircle(Color.White.copy(0.6f), radius = r * 0.18f, center = Offset(size.width * 0.36f, size.height * 0.32f))
    }
}

@Composable
fun Pill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(if (selected) Ink else Ink.copy(0.09f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            color = if (selected) OnInk else Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun GlassPill(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .glass(CircleShape, 0.4f)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}
