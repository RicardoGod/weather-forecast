package com.androidquest.weathermate.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidquest.weathermate.data.location.LocationProvider
import com.androidquest.weathermate.data.mock.MockWeatherData
import com.androidquest.weathermate.data.remote.ApiClient
import com.androidquest.weathermate.data.repository.OpenMeteoRepository
import com.androidquest.weathermate.model.City
import com.androidquest.weathermate.model.CurrentWeather
import com.androidquest.weathermate.model.DailyForecast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(
        val current: CurrentWeather,
        val forecast: List<DailyForecast>
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Searching : SearchUiState
    data class Results(val cities: List<City>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

class WeatherViewModel(
    private val repository: WeatherRepository = OpenMeteoRepository(
        ApiClient.geocodingApi,
        ApiClient.forecastApi
    )
) : ViewModel() {

    private val defaultCity = City("Lisboa", "Portugal", 38.7223, -9.1393)
    private var searchJob: Job? = null
    private var retryAction: () -> Unit = {}

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    init {
        loadWeather(defaultCity)
    }

    /** Pesquisa cidades na Geocoding. Uma pesquisa nova cancela a anterior. */
    fun search(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            clearSearch()
            return
        }
        _searchState.value = SearchUiState.Searching
        searchJob = viewModelScope.launch {
            try {
                val cities = repository.searchCities(query)
                _searchState.value = SearchUiState.Results(cities)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _searchState.value = SearchUiState.Error(e.message ?: "Erro na pesquisa.")
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _searchState.value = SearchUiState.Idle
    }

    fun selectCity(city: City) {
        clearSearch()
        loadWeather(city)
    }

    /** Usa a posição do celular. Só chame depois de a permissão ser concedida. */
    fun selectCurrentLocation(locationProvider: LocationProvider) {
        clearSearch()
        load(retry = { selectCurrentLocation(locationProvider) }) {
            val location = locationProvider.currentLocation()
            City(
                name = "Minha localização",
                country = null,
                latitude = location.latitude,
                longitude = location.longitude
            )
        }
    }

    /** Usado quando o utilizador recusa a permissão: mostra a cidade padrão. */
    fun showDefaultCity() = loadWeather(defaultCity)

    fun retry() = retryAction()

    private fun loadWeather(city: City) {
        load(retry = { loadWeather(city) }) { city }
    }

    private fun load(retry: () -> Unit, resolveCity: suspend () -> City) {
        retryAction = retry
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                val city = resolveCity()
                val snapshot = repository.getWeather(city)
                _uiState.value = WeatherUiState.Success(snapshot.current, snapshot.forecast)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(e.message ?: "Erro desconhecido.")
            }
        }
    }
}