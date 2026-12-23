package ru.skynote.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.skynote.SkyNoteApp

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = ctx.applicationContext as SkyNoteApp
        CoroutineScope(Dispatchers.IO).launch {
            app.db.reminderDao().getActive().forEach {
                AlarmScheduler.schedule(ctx, it.id, it.title, it.timeMillis)
            }
        }
    }
}