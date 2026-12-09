package com.pinboard.app

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings as SettingsIcon
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

private val NoteWidth = 156.dp
private val NoteMinHeight = 150.dp

@Composable
fun PinBoardScreen(openId: MutableState<Int?>, vm: NotesViewModel = viewModel()) {
    val ctx = LocalContext.current
    val all by vm.notes.collectAsStateWithLifecycle()
    val prefs by AppSettings.prefs.collectAsStateWithLifecycle()
    val active = all.filter { !it.done }
    val doneList = all.filter { it.done }

    var editing by remember { mutableStateOf<Note?>(null) }
    var creating by remember { mutableStateOf(false) }
    var showDone by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    var notifOk by remember { mutableStateOf(NotificationManagerCompat.from(ctx).areNotificationsEnabled()) }
    var asked by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notifOk = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        asked = true
    }
    LaunchedEffect(Unit) {
        if (!notifOk) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notifOk = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
    }
    LaunchedEffect(openId.value) {
        val id = openId.value
        if (id != null) {
            vm.notes.value.firstOrNull { it.id == id && !it.done }?.let { editing = it }
            openId.value = null
        }
    }

    Box(Modifier.fillMaxSize()) {
        GlassBackground(prefs.palette)

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(12.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("PinBoard", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Fg)
                    Text(
                        "${active.size} ${plural(active.size)}",
                        fontSize = 13.sp, color = Fg.copy(0.6f)
                    )
                }
                GlassPill(onClick = { showSettings = true }) {
                    Icon(SettingsIcon, contentDescription = "Настройки", modifier = Modifier.size(18.dp), tint = Ink)
                }
                Spacer(Modifier.width(8.dp))
                GlassPill(onClick = { showDone = true }) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp), tint = Fg)
                    Text("Готово: ${doneList.size}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Fg)
                }
            }

            if (!notifOk) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .glass(RoundedCornerShape(18.dp), 0.45f)
                        .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Уведомления выключены, напоминания не придут",
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp, color = Fg
                    )
                    TextButton(onClick = {
                        if (!asked) {
                            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            ctx.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                            )
                        }
                    }) {
                        Text("Включить", color = Color(0xFFB3261E), fontWeight = FontWeight.Bold)
                    }
                }
            }

            BoardArea(
                notes = active,
                redPins = prefs.redPins,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                onTap = { editing = it },
                onMove = { id, x, y -> vm.move(id, x, y) }
            )
        }

        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(28.dp)
                .size(60.dp)
                .shadow(10.dp, CircleShape, ambientColor = Color(0x44000000), spotColor = Color(0x66000000))
                .background(Fg.copy(alpha = 0.9f))
                .clickable { creating = true },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, contentDescription = "Новая заметка", tint = FgInv, modifier = Modifier.size(28.dp))
        }
    }

    if (creating) {
        NoteEditor(
            initial = null,
            defaultFont = prefs.defFont,
            defaultInterval = prefs.defInterval,
            onDismiss = { creating = false },
            onSave = { t, c, f, r, i ->
                vm.add(t, c, f, r, i)
                creating = false
            }
        )
    }
    editing?.let { n ->
        NoteEditor(
            initial = n,
            onDismiss = { editing = null },
            onSave = { t, c, f, r, i ->
                vm.edit(n.id, t, c, f, r, i)
                editing = null
            },
            onDelete = {
                vm.delete(n.id)
                editing = null
            },
            onDone = {
                vm.setDone(n.id, true)
                editing = null
            },
            onSnooze = { m ->
                vm.snooze(n.id, m)
                editing = null
            },
            onTest = { vm.testNotification(n) }
        )
    }
    if (showSettings) {
        SettingsDialog(prefs = prefs, onDismiss = { showSettings = false })
    }
    if (showDone) {
        DoneDialog(
            done = doneList,
            onRestore = { vm.setDone(it.id, false) },
            onDelete = { vm.delete(it.id) },
            onClear = { vm.clearDone() },
            onDismiss = { showDone = false }
        )
    }
}


@Composable
private fun BoardArea(
    notes: List<Note>,
    redPins: Boolean,
    modifier: Modifier,
    onTap: (Note) -> Unit,
    onMove: (Int, Float, Float) -> Unit,
) {
    BoxWithConstraints(modifier.glass(RoundedCornerShape(28.dp), 0.22f)) {
        val density = LocalDensity.current
        val maxXpx = with(density) { (maxWidth - NoteWidth).toPx() }.coerceAtLeast(0f)
        val maxYpx = with(density) { (maxHeight - NoteMinHeight).toPx() }.coerceAtLeast(0f)

        val dotColor = if (LocalDark.current) Color.White.copy(0.10f) else Color.White.copy(0.55f)
        Canvas(Modifier.fillMaxSize()) {
            val step = 26.dp.toPx()
            var yy = step
            while (yy < size.height) {
                var xx = step
                while (xx < size.width) {
                    drawCircle(dotColor, radius = 1.2.dp.toPx(), center = Offset(xx, yy))
                    xx += step
                }
                yy += step
            }
        }

        if (notes.isEmpty()) {
            Text(
                "Нажми +, чтобы приколоть первую заметку",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(40.dp),
                textAlign = TextAlign.Center,
                fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Fg.copy(0.5f)
            )
        }

        val ranks = notes.sortedBy { it.z }.withIndex().associate { it.value.id to it.index }
        notes.sortedBy { it.id }.forEach { n ->
            androidx.compose.runtime.key(n.id) {
                NoteCard(
                    note = n,
                    rank = ranks[n.id] ?: 0,
                    redPin = redPins,
                    maxX = maxXpx,
                    maxY = maxYpx,
                    onTap = { onTap(n) },
                    onMove = { x, y -> onMove(n.id, x, y) }
                )
            }
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    rank: Int,
    redPin: Boolean,
    maxX: Float,
    maxY: Float,
    onTap: () -> Unit,
    onMove: (Float, Float) -> Unit,
) {
    var off by remember { mutableStateOf(Offset(note.x * maxX, note.y * maxY)) }
    var dragging by remember { mutableStateOf(false) }
    LaunchedEffect(note.x, note.y, maxX, maxY) {
        if (!dragging) off = Offset(note.x * maxX, note.y * maxY)
    }
    val scale by animateFloatAsState(if (dragging) 1.05f else 1f, label = "scale")
    val rot by animateFloatAsState(if (dragging) 0f else note.rotation, label = "rot")
    val curMaxX by rememberUpdatedState(maxX)
    val curMaxY by rememberUpdatedState(maxY)
    val curTap by rememberUpdatedState(onTap)
    val curMove by rememberUpdatedState(onMove)

    val shape = RoundedCornerShape(3.dp)
    val base = NoteColors[note.colorIdx.coerceIn(0, NoteColors.lastIndex)]

    Box(
        Modifier
            .zIndex(if (dragging) 1000f else rank.toFloat())
            .offset { IntOffset(off.x.roundToInt(), off.y.roundToInt()) }
            .graphicsLayer {
                rotationZ = rot
                scaleX = scale
                scaleY = scale
            }
            .width(NoteWidth)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { curTap() })
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = {
                        dragging = false
                        if (curMaxX > 0f && curMaxY > 0f) curMove(off.x / curMaxX, off.y / curMaxY)
                    },
                    onDragCancel = { dragging = false },
                    onDrag = { change, drag ->
                        change.consume()
                        off = Offset(
                            (off.x + drag.x).coerceIn(0f, curMaxX),
                            (off.y + drag.y).coerceIn(0f, curMaxY)
                        )
                    }
                )
            }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .shadow(
                    if (dragging) 16.dp else 5.dp, shape,
                    ambientColor = Color(0x33000000), spotColor = Color(0x44000000)
                )
                .background(Brush.verticalGradient(listOf(base, lerp(base, Color.Black, 0.07f))))
                .drawBehind {
                    val r = java.util.Random(note.id.toLong())
                    repeat(70) {
                        drawCircle(
                            Color(0x10000000),
                            radius = 0.6f + r.nextFloat() * 0.9f,
                            center = Offset(r.nextFloat() * size.width, r.nextFloat() * size.height)
                        )
                    }
                }
        ) {
            Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 32.dp, bottom = 12.dp)) {
                Text(
                    note.text,
                    fontSize = note.fontSize.sp,
                    lineHeight = (note.fontSize * 1.25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = NoteInk,
                    maxLines = 8,
                    overflow = TextOverflow.Ellipsis
                )
                if (note.remind) {
                    Row(
                        Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Notifications, contentDescription = null,
                            modifier = Modifier.size(12.dp), tint = NoteInk.copy(0.45f)
                        )
                        Text(intervalLabel(note.intervalMin), fontSize = 11.sp, color = NoteInk.copy(0.5f), fontWeight = FontWeight.Medium)
                    }
                }
            }
            Pin(
                if (redPin) PinColors[0] else PinColors[note.id.mod(PinColors.size)],
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 7.dp)
            )
        }
    }
}
