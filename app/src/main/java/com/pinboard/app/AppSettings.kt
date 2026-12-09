package com.pinboard.app

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Prefs(
    val themeMode: Int = 0, // 0 системная, 1 светлая, 2 тёмная
    val palette: Int = 0,
    val redPins: Boolean = false,
    val defInterval: Int = 60,
    val defFont: Int = 18,
)

object AppSettings {
    private var sp: SharedPreferences? = null
    private val _prefs = MutableStateFlow(Prefs())
    val prefs: StateFlow<Prefs> = _prefs

    @Synchronized
    fun init(ctx: Context) {
        if (sp != null) return
        val s = ctx.applicationContext.getSharedPreferences("pinboard_prefs", Context.MODE_PRIVATE)
        sp = s
        _prefs.value = Prefs(
            themeMode = s.getInt("theme", 0),
            palette = s.getInt("palette", 0),
            redPins = s.getBoolean("redPins", false),
            defInterval = s.getInt("defInterval", 60).coerceIn(1, 720),
            defFont = s.getInt("defFont", 18).coerceIn(14, 30),
        )
    }

    @Synchronized
    fun update(block: (Prefs) -> Prefs) {
        val p = block(_prefs.value)
        _prefs.value = p
        sp?.edit()
            ?.putInt("theme", p.themeMode)
            ?.putInt("palette", p.palette)
            ?.putBoolean("redPins", p.redPins)
            ?.putInt("defInterval", p.defInterval)
            ?.putInt("defFont", p.defFont)
            ?.apply()
    }
}
