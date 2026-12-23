package ru.skynote.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import ru.skynote.MainActivity
import ru.skynote.R

object NotificationHelper {
    const val CHANNEL_ID = "reminders"

    fun createChannel(ctx: Context) {
        val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID, "Напоминания", NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)
    }

    fun show(ctx: Context, id: Long, title: String) {
        val open = PendingIntent.getActivity(
            ctx, id.toInt(),
            Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val done = PendingIntent.getBroadcast(
            ctx, id.toInt() + 1000,
            Intent(ctx, ReminderReceiver::class.java)
                .setAction("ACTION_DONE").putExtra("id", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snooze = PendingIntent.getBroadcast(
            ctx, id.toInt() + 2000,
            Intent(ctx, ReminderReceiver::class.java)
                .setAction("ACTION_SNOOZE").putExtra("id", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Напоминание")
            .setContentText(title)
            .setContentIntent(open)
            .setAutoCancel(true)
            .addAction(0, "Выполнено", done)
            .addAction(0, "Отложить на 10 мин", snooze)
            .build()
        (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .notify(id.toInt(), n)
    }
}