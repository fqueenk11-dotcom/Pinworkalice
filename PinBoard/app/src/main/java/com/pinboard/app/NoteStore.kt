package com.pinboard.app

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import java.io.File

/** Локальное хранилище заметок (JSON-файл во внутренней памяти). Один экземпляр на процесс. */
object NoteStore {
    private var file: File? = null
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes

    @Synchronized
    fun init(ctx: Context) {
        if (file != null) return
        val f = File(ctx.applicationContext.filesDir, "notes.json")
        file = f
        try {
            if (f.exists()) {
                val arr = JSONArray(f.readText())
                _notes.value = (0 until arr.length()).map { Note.fromJson(arr.getJSONObject(it)) }
            }
        } catch (_: Exception) {
        }
    }

    @Synchronized
    fun snapshot(): List<Note> = _notes.value

    @Synchronized
    fun update(block: (List<Note>) -> List<Note>) {
        val n = block(_notes.value)
        _notes.value = n
        save(n)
    }

    private fun save(list: List<Note>) {
        val f = file ?: return
        try {
            val arr = JSONArray()
            list.forEach { arr.put(it.toJson()) }
            val tmp = File(f.parentFile, "notes.json.tmp")
            tmp.writeText(arr.toString())
            if (!tmp.renameTo(f)) f.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }
}
