package com.pinboard.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object Notifier {
    fun createChannel(ctx: Context) {
        val ch = NotificationChannel(C.CHANNEL, "Напоминания", NotificationManager.IMPORTANCE_HIGH)
        ch.description = "Напоминания о заметках"
        ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
    }

    fun cancel(ctx: Context, id: Int) {
        NotificationManagerCompat.from(ctx).cancel(id)
    }

    @Suppress("MissingPermission")
    fun show(ctx: Context, n: Note) {
        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        val open = PendingIntent.getActivity(
            ctx, n.id * 4 + 1,
            Intent(ctx, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(C.EXTRA_NOTE_ID, n.id),
            flags
        )
        val done = PendingIntent.getBroadcast(
            ctx, n.id * 4 + 2,
            Intent(ctx, ActionReceiver::class.java).setAction(C.ACTION_DONE).putExtra(C.EXTRA_NOTE_ID, n.id),
            flags
        )
        val snooze = PendingIntent.getBroadcast(
            ctx, n.id * 4 + 3,
            Intent(ctx, ActionReceiver::class.java).setAction(C.ACTION_SNOOZE).putExtra(C.EXTRA_NOTE_ID, n.id),
            flags
        )

        val body = "«" + n.text + "»"
        val notif = NotificationCompat.Builder(ctx, C.CHANNEL)
            .setSmallIcon(R.drawable.ic_pin)
            .setColor(0xFFE5484D.toInt())
            .setContentTitle("Не забудь!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(open)
            .addAction(0, "Выполнено", done)
            .addAction(0, "Позже", snooze)
            .addAction(0, "Открыть", open)
            .build()
        nm.notify(n.id, notif)
    }
}
