package com.androidquest.weathermate.domain.model

/** Cidade escolhida pelo utilizador, já com coordenadas. */
data class City(
    val name: String,
    val country: String?,
    val latitude: Double,
    val longitude: Double
) {
    /** Mesma localização, mesmo que o nome seja diferente (ex.: "Minha localização"). */
    fun isSameLocation(other: City): Boolean =
        latitude == other.latitude && longitude == other.longitude
}

data class DailyForecast(
    val day: String,
    val condition: String,
    val maxTemperature: Int,
    val minTemperature: Int
)

data class CurrentWeather(
    val city: String,
    val temperature: Int,
    val feelsLike: Int,
    val windSpeed: Int,
    val description: String,
    val max: Int,
    val min: Int
)
