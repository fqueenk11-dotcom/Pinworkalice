package com.pinboard.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun NoteEditor(
    initial: Note?,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Boolean, Int) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null,
    onSnooze: ((Int) -> Unit)? = null,
    onTest: (() -> Unit)? = null,
) {
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var colorIdx by remember { mutableIntStateOf(initial?.colorIdx ?: 0) }
    var font by remember { mutableIntStateOf(initial?.fontSize ?: 18) }
    var remind by remember { mutableStateOf(initial?.remind ?: true) }
    var interval by remember { mutableIntStateOf(initial?.intervalMin ?: 60) }
    var confirmDelete by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (initial == null) {
            delay(200)
            runCatching { focus.requestFocus() }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(16.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .glass(RoundedCornerShape(28.dp), 0.9f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                if (initial == null) "Новая заметка" else "Заметка",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink
            )

            val paper = NoteColors[colorIdx.coerceIn(0, NoteColors.lastIndex)]
            TextField(
                value = text,
                onValueChange = { if (it.length <= 500) text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus),
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(10.dp),
                textStyle = TextStyle(
                    fontSize = font.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    lineHeight = (font * 1.25f).sp
                ),
                placeholder = { Text("Что нужно не забыть?", color = Ink.copy(0.4f)) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = paper,
                    unfocusedContainerColor = paper,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Ink
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                NoteColors.forEachIndexed { i, c ->
                    val sel = i == colorIdx
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(if (sel) 2.5.dp else 1.dp, if (sel) Ink else Color(0x22000000), CircleShape)
                            .clickable { colorIdx = i },
                        contentAlignment = Alignment.Center
                    ) {
                        if (sel) Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp), tint = Ink)
                    }
                }
            }

            Column {
                Text("Размер текста: $font", fontSize = 13.sp, color = Ink.copy(0.7f), fontWeight = FontWeight.Medium)
                Slider(
                    value = font.toFloat(),
                    onValueChange = { font = it.roundToInt() },
                    valueRange = 14f..30f,
                    steps = 15,
                    colors = SliderDefaults.colors(
                        thumbColor = Ink,
                        activeTrackColor = Ink,
                        inactiveTrackColor = Color(0x22000000),
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    )
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Напоминать",
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink
                )
                Switch(
                    checked = remind,
                    onCheckedChange = { remind = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = Ink, checkedThumbColor = Color.White)
                )
            }

            AnimatedVisibility(remind) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Повторять каждые", fontSize = 13.sp, color = Ink.copy(0.7f), fontWeight = FontWeight.Medium)
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Intervals.forEach { m -> Pill(intervalLabel(m), interval == m) { interval = m } }
                    }
                    if (initial != null && initial.remind && !initial.done && interval == initial.intervalMin) {
                        val fmt = SimpleDateFormat("d MMM, HH:mm", Locale("ru"))
                        Text(
                            "Следующее: " + fmt.format(Date(initial.nextAt)),
                            fontSize = 12.sp, color = Ink.copy(0.55f)
                        )
                    }
                }
            }

            if (onSnooze != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Отложить напоминание на", fontSize = 13.sp, color = Ink.copy(0.7f), fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 60, 180).forEach { m -> Pill(intervalLabel(m), false) { onSnooze(m) } }
                    }
                }
            }

            if (onDelete != null || onDone != null) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (onDelete != null) {
                        TextButton(onClick = { if (confirmDelete) onDelete() else confirmDelete = true }) {
                            Text(
                                if (confirmDelete) "Точно удалить?" else "Удалить",
                                color = Color(0xFFD64545), fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Box(Modifier.weight(1f))
                    if (onTest != null) {
                        TextButton(onClick = onTest) { Text("Тест", color = Ink.copy(0.7f)) }
                    }
                    if (onDone != null) {
                        TextButton(onClick = onDone) { Text("Выполнено", color = Ink, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }

            Button(
                onClick = { onSave(text.trim(), colorIdx, font, remind, interval) },
                enabled = text.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White)
            ) {
                Text(if (initial == null) "Приколоть" else "Сохранить", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun DoneDialog(
    done: List<Note>,
    onRestore: (Note) -> Unit,
    onDelete: (Note) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(16.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .glass(RoundedCornerShape(28.dp), 0.9f)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Выполненные",
                    modifier = Modifier.weight(1f),
                    fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink
                )
                if (done.isNotEmpty()) {
                    TextButton(onClick = onClear) { Text("Очистить", color = Color(0xFFD64545)) }
                }
            }
            if (done.isEmpty()) {
                Text("Пока пусто", color = Ink.copy(0.6f), fontSize = 15.sp)
            } else {
                LazyColumn(Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(done, key = { it.id }) { n ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(NoteColors[n.colorIdx.coerceIn(0, NoteColors.lastIndex)])
                                .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                n.text,
                                modifier = Modifier.weight(1f),
                                maxLines = 2, overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Ink
                            )
                            TextButton(onClick = { onRestore(n) }) { Text("Вернуть", color = Ink) }
                            IconButton(onClick = { onDelete(n) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Ink.copy(0.7f))
                            }
                        }
                    }
                }
            }
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White)
            ) { Text("Закрыть", fontWeight = FontWeight.SemiBold) }
        }
    }
}
