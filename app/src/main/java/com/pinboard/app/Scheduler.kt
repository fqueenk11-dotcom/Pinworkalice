package com.pinboard.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * Один будильник на всё приложение: ставится на ближайшее время среди активных заметок.
 * setAndAllowWhileIdle не требует разрешения на точные будильники и экономит батарею,
 * но Android может сдвинуть срабатывание (в Doze - на несколько минут).
 */
object Scheduler {
    private fun pending(ctx: Context): PendingIntent = PendingIntent.getBroadcast(
        ctx, 0,
        Intent(ctx, AlarmReceiver::class.java).setAction(C.ACTION_TICK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun reschedule(ctx: Context) {
        NoteStore.init(ctx)
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        val pi = pending(ctx)
        val next = NoteStore.snapshot()
            .filter { it.remind && !it.done }
            .minOfOrNull { it.nextAt }
        if (next == null) {
            am.cancel(pi)
            return
        }
        val at = maxOf(next, System.currentTimeMillis() + 1500)
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }
}
