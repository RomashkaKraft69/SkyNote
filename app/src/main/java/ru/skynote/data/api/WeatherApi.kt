package ru.skynote.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class OpenMeteoResponse(
    @SerialName("current") val current: Current? = null,
    @SerialName("hourly") val hourly: Hourly? = null,
    @SerialName("daily") val daily: Daily? = null,
    @SerialName("current_units") val units: CurrentUnits? = null
)

@Serializable data class Current(
    @SerialName("temperature_2m") val temp: Double? = null,
    @SerialName("relative_humidity_2m") val humidity: Int? = null,
    @SerialName("apparent_temperature") val feelsLike: Double? = null,
    @SerialName("surface_pressure") val pressure: Double? = null,
    @SerialName("wind_speed_10m") val wind: Double? = null,
    @SerialName("weather_code") val code: Int? = null,
    @SerialName("visibility") val visibility: Double? = null
)

@Serializable data class CurrentUnits(@SerialName("temperature_2m") val tempUnit: String? = null)

@Serializable data class Hourly(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m") val temp: List<Double> = emptyList(),
    @SerialName("precipitation_probability") val precip: List<Int> = emptyList(),
    @SerialName("wind_speed_10m") val wind: List<Double> = emptyList()
)

@Serializable data class Daily(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m_max") val max: List<Double> = emptyList(),
    @SerialName("temperature_2m_min") val min: List<Double> = emptyList(),
    @SerialName("weather_code") val code: List<Int> = emptyList()
)

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String =
            "temperature_2m,relative_humidity_2m,apparent_temperature,surface_pressure,wind_speed_10m,weather_code,visibility",
        @Query("hourly") hourly: String =
            "temperature_2m,precipitation_probability,wind_speed_10m",
        @Query("daily") daily: String =
            "temperature_2m_max,temperature_2m_min,weather_code",
        @Query("forecast_days") days: Int = 7,
        @Query("timezone") tz: String = "auto"
    ): OpenMeteoResponse

    companion object {
        fun create(): WeatherApi {
            val json = Json { ignoreUnknownKeys = true }
            return Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(WeatherApi::class.java)
        }
    }
}