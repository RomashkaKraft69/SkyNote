package ru.skynote.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ru.skynote.SkyNoteApp
import java.util.concurrent.TimeUnit

class CleanTrashWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val dao = (applicationContext as SkyNoteApp).db.noteDao()
        val threshold = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        dao.purgeTrash(threshold)
        return Result.success()
    }

    companion object {
        fun enqueue(ctx: Context) {
            val req = PeriodicWorkRequestBuilder<CleanTrashWorker>(1, TimeUnit.DAYS).build()
            WorkManager.getInstance(ctx)
                .enqueueUniquePeriodicWork("clean_trash", ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}