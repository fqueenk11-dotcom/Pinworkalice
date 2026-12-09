package com.pinboard.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Срабатывает по будильнику: показывает просроченные напоминания и ставит следующий будильник. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NoteStore.init(context)
        val now = System.currentTimeMillis()
        val due = NoteStore.snapshot().filter { it.remind && !it.done && it.nextAt <= now + 2000 }
        if (due.isNotEmpty()) {
            val ids = due.map { it.id }.toSet()
            NoteStore.update { list ->
                list.map { n -> if (n.id in ids) n.copy(nextAt = now + n.intervalMin * 60_000L) else n }
            }
            due.forEach { Notifier.show(context, it) }
        }
        Scheduler.reschedule(context)
    }
}

/** Кнопки в уведомлении: Выполнено / Позже. */
class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NoteStore.init(context)
        val id = intent.getIntExtra(C.EXTRA_NOTE_ID, -1)
        if (id < 0) return
        val now = System.currentTimeMillis()
        when (intent.action) {
            C.ACTION_DONE -> NoteStore.update { l ->
                l.map { if (it.id == id) it.copy(done = true) else it }
            }
            C.ACTION_SNOOZE -> NoteStore.update { l ->
                l.map { if (it.id == id) it.copy(remind = true, nextAt = now + C.SNOOZE_MIN * 60_000L) else it }
            }
        }
        Notifier.cancel(context, id)
        Scheduler.reschedule(context)
    }
}

/** Перезагрузка телефона, смена времени/часового пояса, обновление приложения. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Scheduler.reschedule(context)
    }
}
