package ru.skynote.data.repo

import ru.skynote.data.db.NoteDao
import ru.skynote.data.db.NoteEntity

class NotesRepository(private val dao: NoteDao) {
    fun observe(q: String) = dao.observeNotes(q)
    suspend fun save(n: NoteEntity) = dao.upsert(n)
    suspend fun trash(id: Long) = dao.moveToTrash(id)
    suspend fun restore(id: Long) = dao.restore(id)
    suspend fun get(id: Long) = dao.getById(id)
}