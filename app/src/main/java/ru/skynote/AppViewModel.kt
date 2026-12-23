package ru.skynote

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.skynote.alarm.AlarmScheduler
import ru.skynote.data.api.OpenMeteoResponse
import ru.skynote.data.db.NoteEntity
import ru.skynote.data.db.ReminderEntity

class AppViewModel(app: SkyNoteApp) : AndroidViewModel(app) {
    private val app = app

    val notes = app.notesRepo.observe("")
    val reminders = app.remindersRepo.observeAll()
    val upcoming = app.remindersRepo.observeUpcoming(System.currentTimeMillis())
    val settings = app.settings

    private val _weather = MutableStateFlow<OpenMeteoResponse?>(null)
    val weather: StateFlow<OpenMeteoResponse?> = _weather

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun refreshWeather(city: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            app.weatherRepo.load(city, lat, lon)
                .onSuccess { _weather.value = it; _error.value = null }
                .onFailure { _error.value = "Не удалось загрузить погоду. Показаны последние данные." }
        }
    }

    fun saveNote(note: NoteEntity) = viewModelScope.launch { app.notesRepo.save(note) }
    fun trash(id: Long) = viewModelScope.launch { app.notesRepo.trash(id) }
    fun restore(id: Long) = viewModelScope.launch { app.notesRepo.restore(id) }
    fun refreshWeatherByCity(city: String) {
        viewModelScope.launch {
            app.weatherRepo.loadByCity(city)
                .onSuccess { _weather.value = it; _error.value = null }
                .onFailure { _error.value = "Не удалось загрузить погоду для «$city». Проверьте название или интернет." }
        }
    }
    fun saveReminder(r: ReminderEntity) = viewModelScope.launch {
        val id = app.remindersRepo.save(r)
        AlarmScheduler.schedule(getApplication(), id, r.title, r.timeMillis)
    }
    fun doneReminder(id: Long) = viewModelScope.launch { app.remindersRepo.done(id) }
}