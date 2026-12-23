package ru.skynote.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object AlarmScheduler {
    fun schedule(ctx: Context, id: Long, title: String, atMillis: Long) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            ctx, id.toInt(),
            Intent(ctx, ReminderReceiver::class.java)
                .putExtra("id", id).putExtra("title", title),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    fun cancel(ctx: Context, id: Long) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            ctx, id.toInt(),
            Intent(ctx, ReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pi)
    }
}

fun nextTime(from: Long, repeat: String): Long {
    val c = Calendar.getInstance().apply { timeInMillis = from }
    return when (repeat) {
        "DAILY" -> c.apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
        "WEEKDAYS" -> {
            do { c.add(Calendar.DAY_OF_YEAR, 1) }
            while (c.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)
            c.timeInMillis
        }
        "WEEKLY" -> c.apply { add(Calendar.WEEK_OF_YEAR, 1) }.timeInMillis
        "MONTHLY" -> c.apply { add(Calendar.MONTH, 1) }.timeInMillis
        else -> from
    }
}