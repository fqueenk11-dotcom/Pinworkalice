package com.pinboard.app

import org.json.JSONObject

object C {
    const val CHANNEL = "reminders"
    const val EXTRA_NOTE_ID = "note_id"
    const val ACTION_TICK = "com.pinboard.app.TICK"
    const val ACTION_DONE = "com.pinboard.app.DONE"
    const val ACTION_SNOOZE = "com.pinboard.app.SNOOZE"
    const val SNOOZE_MIN = 15
}

data class Note(
    val id: Int,
    val text: String,
    val colorIdx: Int = 0,
    val x: Float = 0.1f,
    val y: Float = 0.1f,
    val rotation: Float = 0f,
    val fontSize: Int = 18,
    val remind: Boolean = true,
    val intervalMin: Int = 60,
    val nextAt: Long = 0L,
    val done: Boolean = false,
    val z: Long = 0L,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("text", text)
        put("c", colorIdx)
        put("x", x.toDouble())
        put("y", y.toDouble())
        put("r", rotation.toDouble())
        put("fs", fontSize)
        put("rem", remind)
        put("int", intervalMin)
        put("next", nextAt)
        put("done", done)
        put("z", z)
    }

    companion object {
        fun fromJson(o: JSONObject) = Note(
            id = o.getInt("id"),
            text = o.optString("text"),
            colorIdx = o.optInt("c"),
            x = o.optDouble("x", 0.1).toFloat(),
            y = o.optDouble("y", 0.1).toFloat(),
            rotation = o.optDouble("r", 0.0).toFloat(),
            fontSize = o.optInt("fs", 18),
            remind = o.optBoolean("rem", true),
            intervalMin = o.optInt("int", 60),
            nextAt = o.optLong("next"),
            done = o.optBoolean("done"),
            z = o.optLong("z"),
        )
    }
}
