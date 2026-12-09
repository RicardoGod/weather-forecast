package com.androidquest.weathermate.ui


import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.androidquest.weathermate.ui.state.WeatherUiState
import com.androidquest.weathermate.viewmodel.WeatherViewModel

private enum class AppTab(val label: String, val icon: ImageVector) {
    Home("Início", Icons.Filled.Home),
    Favorites("Favoritos", Icons.Filled.Favorite)
}

/**
 * Estrutura da app: barra inferior com duas abas (Início e Favoritos).
 * A rota guarda só o que é de interface: aba atual e texto da pesquisa.
 */
@Composable
fun WeatherRoute(viewModel: WeatherViewModel = viewModel()) {
    val favorites by viewModel.favorites.collectAsState()
    var tab by rememberSaveable { mutableStateOf(AppTab.Home) }
    var query by rememberSaveable { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (tab) {
                AppTab.Home -> HomeContent(
                    viewModel = viewModel,
                    query = query,
                    onQueryChange = { query = it }
                )

                AppTab.Favorites -> FavoritesScreen(
                    favorites = favorites,
                    onSelect = { city ->
                        // Carrega os detalhes e volta para a tela inicial.
                        viewModel.selectCity(city)
                        tab = AppTab.Home
                    },
                    onRemove = { city -> viewModel.removeFavorite(city) }
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    viewModel: WeatherViewModel,
    query: String,
    onQueryChange: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val isFavorite by viewModel.isCurrentFavorite.collectAsState()

    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) {
            viewModel.selectCurrentLocation()
        } else {
            viewModel.showDefaultCity()
        }
    }

    val onUseMyLocation: () -> Unit = {
        val hasPermission = locationPermissions.any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (hasPermission) {
            viewModel.selectCurrentLocation()
        } else {
            permissionLauncher.launch(locationPermissions)
        }
    }

    // Se houver dados (atuais ou anteriores), a tela fica visível durante loading e erro.
    val content = when (val s = state) {
        is WeatherUiState.Success -> s.content
        is WeatherUiState.Loading -> s.previous
        is WeatherUiState.Error -> s.previous
    }
    val isLoading = state is WeatherUiState.Loading
    val errorMessage = (state as? WeatherUiState.Error)?.message

    when {
        content != null -> WeatherScreen(
            current = content.current,
            forecast = content.forecast,
            query = query,
            onQueryChange = { newQuery ->
                onQueryChange(newQuery)
                if (newQuery.isBlank()) viewModel.clearSearch()
            },
            searchState = searchState,
            onSearch = { viewModel.search(query) },
            onCitySelected = { city ->
                onQueryChange("")
                viewModel.selectCity(city)
            },
            onUseMyLocation = onUseMyLocation,
            isFavorite = isFavorite,
            onToggleFavorite = { viewModel.toggleFavorite() },
            isLoading = isLoading,
            errorMessage = errorMessage,
            onRetry = { viewModel.retry() }
        )

        errorMessage != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = errorMessage, style = MaterialTheme.typography.bodyLarge)
                Button(
                    onClick = { viewModel.retry() },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Tentar novamente")
                }
            }
        }

        else -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}