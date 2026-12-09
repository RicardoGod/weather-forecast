package com.androidquest.weathermate.ui.state

import com.androidquest.weathermate.domain.model.City
import com.androidquest.weathermate.domain.model.CurrentWeather
import com.androidquest.weathermate.domain.model.DailyForecast


/** Dados de tempo já carregados. A tela continua a mostrá-los durante uma atualização. */
data class WeatherContent(
    val current: CurrentWeather,
    val forecast: List<DailyForecast>
)

sealed interface WeatherUiState {
    /** Pedido em curso. Se já houver dados anteriores, a tela continua visível. */
    data class Loading(val previous: WeatherContent? = null) : WeatherUiState
    data class Success(val content: WeatherContent) : WeatherUiState
    /** Falha. Se havia dados anteriores, eles continuam visíveis com um aviso. */
    data class Error(val message: String, val previous: WeatherContent? = null) : WeatherUiState
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Searching : SearchUiState
    data class Results(val cities: List<City>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}