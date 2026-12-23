package ru.skynote.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.skynote.SkyNoteApp

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getLongExtra("id", -1)
        val title = intent.getStringExtra("title") ?: "Напоминание"
        val app = ctx.applicationContext as SkyNoteApp
        when (intent.action) {
            "ACTION_DONE" -> {
                CoroutineScope(Dispatchers.IO).launch { app.db.reminderDao().markDone(id) }
            }
            "ACTION_SNOOZE" -> {
                AlarmScheduler.schedule(ctx, id, title, System.currentTimeMillis() + 10 * 60_000)
            }
            else -> {
                NotificationHelper.show(ctx, id, title)
                CoroutineScope(Dispatchers.IO).launch {
                    val r = app.db.reminderDao().getActive().firstOrNull { it.id == id }
                    if (r != null && r.repeatType != "ONCE") {
                        val next = nextTime(r.timeMillis, r.repeatType)
                        AlarmScheduler.schedule(ctx, r.id, r.title, next)
                    }
                }
            }
        }
    }
}