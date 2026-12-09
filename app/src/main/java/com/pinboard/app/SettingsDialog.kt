package com.pinboard.app

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
private fun Label(t: String) {
    Text(t, fontSize = 13.sp, color = Ink.copy(0.7f), fontWeight = FontWeight.Medium)
}

@Composable
fun SettingsDialog(prefs: Prefs, onDismiss: () -> Unit) {
    var font by remember { mutableIntStateOf(prefs.defFont) }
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
            Text("Настройки", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)

            Label("Тема")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Системная", "Светлая", "Тёмная").forEachIndexed { i, n ->
                    Pill(n, prefs.themeMode == i) { AppSettings.update { it.copy(themeMode = i) } }
                }
            }

            Label("Фон доски")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Palettes.forEachIndexed { i, p ->
                    Pill(p.name, prefs.palette == i) { AppSettings.update { it.copy(palette = i) } }
                }
            }

            Label("Булавки")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("Разноцветные", !prefs.redPins) { AppSettings.update { it.copy(redPins = false) } }
                Pill("Красные", prefs.redPins) { AppSettings.update { it.copy(redPins = true) } }
            }

            Label("Размер текста в новых заметках: $font")
            FontSlider(font, onChange = { font = it }, onFinished = { AppSettings.update { p -> p.copy(defFont = font) } })

            Label("Интервал напоминаний в новых заметках")
            IntervalPicker(prefs.defInterval) { m ->
                if (m != null) AppSettings.update { it.copy(defInterval = m) }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = OnInk)
            ) { Text("Готово", fontWeight = FontWeight.SemiBold) }
        }
    }
}
