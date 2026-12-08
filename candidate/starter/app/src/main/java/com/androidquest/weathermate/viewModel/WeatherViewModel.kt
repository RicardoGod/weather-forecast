package com.androidquest.weathermate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.androidquest.weathermate.data.local.AppDatabase
import com.androidquest.weathermate.data.location.LocationProvider
import com.androidquest.weathermate.data.remote.ApiClient
import com.androidquest.weathermate.data.repository.FavoritesRepository
import com.androidquest.weathermate.data.repository.OpenMeteoRepository
import com.androidquest.weathermate.data.repository.RoomFavoritesRepository
import com.androidquest.weathermate.data.repository.WeatherRepository
import com.androidquest.weathermate.domain.model.City
import com.androidquest.weathermate.ui.state.SearchUiState
import com.androidquest.weathermate.ui.state.WeatherContent
import com.androidquest.weathermate.ui.state.WeatherUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Coordena estado e ações. As dependências são criadas aqui, e a UI só envia eventos.
 * AndroidViewModel recebe só o Application, o que permite o viewModel() padrão do Compose.
 */
class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val weatherRepository: WeatherRepository =
        OpenMeteoRepository(ApiClient.geocodingApi, ApiClient.forecastApi)
    private val favoritesRepository: FavoritesRepository =
        RoomFavoritesRepository(AppDatabase.get(application).favoriteCityDao())
    private val locationProvider = LocationProvider(application)
    private val defaultCity = City("Lisboa", "Portugal", 38.7223, -9.1393)

    private var searchJob: Job? = null
    private var loadJob: Job? = null
    private var retryAction: () -> Unit = {}

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    /** Cidade cujo tempo está na tela. */
    private val _currentCity = MutableStateFlow<City?>(null)

    val favorites: StateFlow<List<City>> = favoritesRepository.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val isCurrentFavorite: StateFlow<Boolean> =
        combine(favorites, _currentCity) { list, city ->
            city != null && list.any { it.isSameLocation(city) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    // Deve vir depois das propriedades acima, porque o init usa todas elas.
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
                val cities = weatherRepository.searchCities(query)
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
    fun selectCurrentLocation() {
        clearSearch()
        load(retry = { selectCurrentLocation() }) {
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
    fun showDefaultCity() {
        loadWeather(defaultCity)
    }

    fun retry() = retryAction()

    /** Adiciona ou remove a cidade atual dos favoritos. */
    fun toggleFavorite() {
        val city = _currentCity.value ?: return
        val alreadyFavorite = favorites.value.any { it.isSameLocation(city) }
        viewModelScope.launch {
            if (alreadyFavorite) {
                favoritesRepository.removeFavorite(city)
            } else {
                favoritesRepository.addFavorite(city)
            }
        }
    }

    fun removeFavorite(city: City) {
        viewModelScope.launch {
            favoritesRepository.removeFavorite(city)
        }
    }

    private fun loadWeather(city: City) {
        load(retry = { loadWeather(city) }) { city }
    }

    private fun load(retry: () -> Unit, resolveCity: suspend () -> City) {
        retryAction = retry
        val previous = currentContent()
        _uiState.value = WeatherUiState.Loading(previous)

        // Um pedido novo cancela o anterior, para o resultado antigo não sobrescrever o novo.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            try {
                val city = resolveCity()
                _currentCity.value = city
                val snapshot = weatherRepository.getWeather(city)
                _uiState.value = WeatherUiState.Success(
                    WeatherContent(snapshot.current, snapshot.forecast)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(
                    message = e.message ?: "Erro desconhecido.",
                    previous = previous
                )
            }
        }
    }

    /** Dados que a tela pode continuar a mostrar agora, se existirem. */
    private fun currentContent(): WeatherContent? =
        when (val state = _uiState.value) {
            is WeatherUiState.Success -> state.content
            is WeatherUiState.Loading -> state.previous
            is WeatherUiState.Error -> state.previous
        }
}
