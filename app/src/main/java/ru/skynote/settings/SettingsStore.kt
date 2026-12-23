package ru.skynote.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("skynote_settings")

class SettingsStore(private val ctx: Context) {
    private val THEME_KEY = stringPreferencesKey("theme")
    private val CITY_KEY = stringPreferencesKey("city")
    private val UNITS_KEY = stringPreferencesKey("units")

    val theme = ctx.ds.data.map { it[THEME_KEY] ?: "system" }
    val defaultCity = ctx.ds.data.map { it[CITY_KEY] ?: "Москва" }
    val units = ctx.ds.data.map { it[UNITS_KEY] ?: "C" }

    suspend fun setTheme(v: String) = ctx.ds.edit { it[THEME_KEY] = v }
    suspend fun setCity(v: String) = ctx.ds.edit { it[CITY_KEY] = v }
    suspend fun setUnits(v: String) = ctx.ds.edit { it[UNITS_KEY] = v }
}