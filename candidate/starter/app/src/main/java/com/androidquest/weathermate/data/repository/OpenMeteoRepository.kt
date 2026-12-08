package com.androidquest.weathermate.data.repository

import com.androidquest.weathermate.data.remote.ForecastApi
import com.androidquest.weathermate.data.remote.GeocodingApi
import com.androidquest.weathermate.data.viewModel.WeatherRepository
import com.androidquest.weathermate.data.viewModel.WeatherSnapshot
import com.androidquest.weathermate.domain.describeWeatherCode
import com.androidquest.weathermate.model.City
import com.androidquest.weathermate.model.CurrentWeather
import com.androidquest.weathermate.model.DailyForecast
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt


class WeatherException(message: String, cause: Throwable? = null) : Exception(message, cause)

class OpenMeteoRepository(
    private val geocodingApi: GeocodingApi,
    private val forecastApi: ForecastApi,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : WeatherRepository {

    override suspend fun searchCities(query: String): List<City> = withContext(dispatcher) {
        val name = query.trim()
        if (name.length < 2) return@withContext emptyList()

        val response = safeCall {
            geocodingApi.search(name = name, count = 5, language = "pt", format = "json")
        }
        response.results.orEmpty().map {
            City(name = it.name, country = it.country, latitude = it.latitude, longitude = it.longitude)
        }
    }

    override suspend fun getWeather(city: City): WeatherSnapshot = withContext(dispatcher) {
        val response = safeCall {
            forecastApi.forecast(
                latitude = city.latitude,
                longitude = city.longitude,
                current = CURRENT_FIELDS,
                daily = DAILY_FIELDS,
                timezone = "auto"
            )
        }
        val current = response.current ?: throw WeatherException("Resposta sem dados atuais.")
        val daily = response.daily ?: throw WeatherException("Resposta sem previsão diária.")

        val days = daily.time.indices.mapNotNull { i ->
            if (i >= daily.weatherCode.size ||
                i >= daily.maxTemperature.size ||
                i >= daily.minTemperature.size
            ) {
                null // dados incompletos para este dia: ignora em vez de falhar
            } else {
                DailyForecast(
                    day = if (i == 0) "Hoje" else dayLabel(daily.time[i]),
                    condition = describeWeatherCode(daily.weatherCode[i]),
                    maxTemperature = daily.maxTemperature[i].roundToInt(),
                    minTemperature = daily.minTemperature[i].roundToInt()
                )
            }
        }
        if (days.isEmpty()) throw WeatherException("Não há previsão disponível para esta cidade.")

        WeatherSnapshot(
            current = CurrentWeather(
                city = city.name,
                temperature = current.temperature.roundToInt(),
                feelsLike = current.apparentTemperature.roundToInt(),
                windSpeed = current.windSpeed.roundToInt(),
                description = describeWeatherCode(current.weatherCode),
                max = days.first().maxTemperature,
                min = days.first().minTemperature
            ),
            forecast = days
        )
    }

    private suspend fun <T> safeCall(block: suspend () -> T): T =
        try {
            block()
        } catch (e: HttpException) {
            throw WeatherException("Erro do servidor (${e.code()}). Tente novamente.", e)
        } catch (e: IOException) {
            throw WeatherException("Sem ligação à internet. Tente novamente.", e)
        }

    /** "2026-11-30" -> "Seg". */
    private fun dayLabel(isoDate: String): String =
        runCatching {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate)
            SimpleDateFormat("EEE", Locale.forLanguageTag("pt-PT"))
                .format(date!!)
                .replaceFirstChar { it.uppercase() }
        }.getOrDefault(isoDate)

    private companion object {
        const val CURRENT_FIELDS = "temperature_2m,apparent_temperature,wind_speed_10m,weather_code"
        const val DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min"
    }
}
