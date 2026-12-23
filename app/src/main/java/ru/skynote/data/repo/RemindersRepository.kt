package ru.skynote.data.repo

import ru.skynote.data.db.ReminderDao
import ru.skynote.data.db.ReminderEntity

class RemindersRepository(private val dao: ReminderDao) {
    fun observeAll() = dao.observeAll()
    fun observeUpcoming(now: Long) = dao.observeUpcoming(now)
    suspend fun save(r: ReminderEntity) = dao.upsert(r)
    suspend fun done(id: Long) = dao.markDone(id)
    suspend fun active() = dao.getActive()
}