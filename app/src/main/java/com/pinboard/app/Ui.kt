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
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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

val Ink = Color(0xFF2B2A33)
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
val Intervals = listOf(15, 30, 60, 120, 180, 360, 720)

fun intervalLabel(m: Int): String = if (m < 60) "$m мин" else "${m / 60} ч"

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

/** Матовое стекло: полупрозрачная заливка, светлая кромка, мягкая тень. */
fun Modifier.glass(shape: Shape, alpha: Float = 0.3f): Modifier = this
    .shadow(8.dp, shape, ambientColor = Color(0x1F000000), spotColor = Color(0x26000000))
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy((alpha + 0.12f).coerceIn(0f, 1f)),
                Color.White.copy((alpha - 0.06f).coerceIn(0f, 1f))
            )
        )
    )
    .border(
        1.dp,
        Brush.linearGradient(listOf(Color.White.copy(0.85f), Color.White.copy(0.2f))),
        shape
    )

@Composable
fun PinBoardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Ink, onPrimary = Color.White, surface = Color.White),
        content = content
    )
}

@Composable
fun GlassBackground() {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(Color(0xFFFFE5EC), Color(0xFFE7EAFF), Color(0xFFDDF5F0)))
            )
    ) {
        Box(
            Modifier
                .offset(x = (-70).dp, y = 60.dp)
                .size(260.dp)
                .blur(80.dp, BlurredEdgeTreatment.Unbounded)
                .background(Color(0xAAFFA3C4), CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 80.dp, y = (-40).dp)
                .size(240.dp)
                .blur(80.dp, BlurredEdgeTreatment.Unbounded)
                .background(Color(0xAA9CC4FF), CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = 20.dp, y = 80.dp)
                .size(280.dp)
                .blur(90.dp, BlurredEdgeTreatment.Unbounded)
                .background(Color(0xAA9DE3CF), CircleShape)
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
            .background(if (selected) Ink else Color(0x14000000))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else Ink,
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
