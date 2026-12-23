package ru.skynote.data.repo

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import ru.skynote.data.api.GeocodingApi
import ru.skynote.data.api.OpenMeteoResponse
import ru.skynote.data.api.WeatherApi
import ru.skynote.data.db.WeatherCacheEntity
import ru.skynote.data.db.WeatherDao

class WeatherRepository(
    private val api: WeatherApi,
    private val geo: GeocodingApi,
    private val dao: WeatherDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun load(city: String, lat: Double, lon: Double): Result<OpenMeteoResponse> {
        return try {
            val resp = api.forecast(lat, lon)
            dao.put(WeatherCacheEntity(city, json.encodeToString(resp), System.currentTimeMillis()))
            Result.success(resp)
        } catch (e: Exception) {
            val cached = dao.get(city)
            if (cached != null) Result.success(json.decodeFromString(cached.payloadJson))
            else Result.failure(e)
        }
    }

    suspend fun loadByCity(city: String): Result<OpenMeteoResponse> {
        return try {
            val geoResp = geo.search(city)
            val place = geoResp.results.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("Город не найден"))
            val resp = api.forecast(place.latitude, place.longitude)
            dao.put(WeatherCacheEntity(city, json.encodeToString(resp), System.currentTimeMillis()))
            Result.success(resp)
        } catch (e: Exception) {
            val cached = dao.get(city)
            if (cached != null) Result.success(json.decodeFromString(cached.payloadJson))
            else Result.failure(e)
        }
    }
}