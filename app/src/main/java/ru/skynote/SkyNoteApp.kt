package ru.skynote

import android.app.Application
import androidx.room.Room
import ru.skynote.alarm.NotificationHelper
import ru.skynote.data.api.WeatherApi
import ru.skynote.data.db.AppDatabase
import ru.skynote.data.repo.NotesRepository
import ru.skynote.data.repo.RemindersRepository
import ru.skynote.data.repo.WeatherRepository
import ru.skynote.settings.SettingsStore
import ru.skynote.work.CleanTrashWorker
import ru.skynote.data.api.GeocodingApi

class SkyNoteApp : Application() {
    lateinit var db: AppDatabase
    lateinit var weatherRepo: WeatherRepository
    lateinit var notesRepo: NotesRepository
    lateinit var remindersRepo: RemindersRepository
    lateinit var settings: SettingsStore

    override fun onCreate() {
        super.onCreate()
        db = Room.databaseBuilder(this, AppDatabase::class.java, "skynote.db").build()
        weatherRepo = WeatherRepository(
            WeatherApi.create(),
            GeocodingApi.create(),
            db.weatherDao()
        )
        notesRepo = NotesRepository(db.noteDao())
        remindersRepo = RemindersRepository(db.reminderDao())
        settings = SettingsStore(this)
        NotificationHelper.createChannel(this)
        CleanTrashWorker.enqueue(this)
    }
}