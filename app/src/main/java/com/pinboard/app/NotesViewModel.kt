package com.pinboard.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

class NotesViewModel(app: Application) : AndroidViewModel(app) {
    init {
        NoteStore.init(app)
    }

    val notes: StateFlow<List<Note>> = NoteStore.notes

    private fun mutate(block: (List<Note>) -> List<Note>) {
        NoteStore.update(block)
        Scheduler.reschedule(getApplication())
    }

    fun add(text: String, colorIdx: Int, font: Int, remind: Boolean, interval: Int) = mutate { l ->
        var id = (System.currentTimeMillis() / 1000 % 1_000_000_000L).toInt()
        while (l.any { it.id == id }) id++
        val now = System.currentTimeMillis()
        l + Note(
            id = id,
            text = text.trim(),
            colorIdx = colorIdx,
            x = Random.nextFloat() * 0.9f,
            y = Random.nextFloat() * 0.8f,
            rotation = Random.nextFloat() * 8f - 4f,
            fontSize = font,
            remind = remind,
            intervalMin = interval,
            nextAt = now + interval * 60_000L,
            z = now,
        )
    }

    fun edit(id: Int, text: String, colorIdx: Int, font: Int, remind: Boolean, interval: Int) = mutate { l ->
        val now = System.currentTimeMillis()
        l.map { n ->
            if (n.id != id) n else {
                val resched = remind && (!n.remind || interval != n.intervalMin)
                n.copy(
                    text = text.trim(), colorIdx = colorIdx, fontSize = font,
                    remind = remind, intervalMin = interval,
                    nextAt = if (resched) now + interval * 60_000L else n.nextAt
                )
            }
        }
    }

    fun move(id: Int, x: Float, y: Float) = mutate { l ->
        val now = System.currentTimeMillis()
        l.map { if (it.id == id) it.copy(x = x.coerceIn(0f, 1f), y = y.coerceIn(0f, 1f), z = now) else it }
    }

    fun delete(id: Int) {
        Notifier.cancel(getApplication(), id)
        mutate { l -> l.filter { it.id != id } }
    }

    fun setDone(id: Int, done: Boolean) {
        if (done) Notifier.cancel(getApplication(), id)
        mutate { l ->
            val now = System.currentTimeMillis()
            l.map {
                if (it.id != id) it
                else it.copy(done = done, nextAt = if (!done) now + it.intervalMin * 60_000L else it.nextAt, z = now)
            }
        }
    }

    fun snooze(id: Int, minutes: Int) {
        Notifier.cancel(getApplication(), id)
        mutate { l ->
            l.map { if (it.id == id) it.copy(remind = true, nextAt = System.currentTimeMillis() + minutes * 60_000L) else it }
        }
    }

    fun clearDone() {
        mutate { l -> l.filter { !it.done } }
    }

    fun testNotification(n: Note) {
        Notifier.show(getApplication(), n)
    }
}
