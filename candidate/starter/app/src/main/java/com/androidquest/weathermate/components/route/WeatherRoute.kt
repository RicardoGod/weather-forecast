package com.androidquest.weathermate.data.viewModel

import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationProvider
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

import com.androidquest.weathermate.screen.WeatherScreen

/**
 * Liga o ViewModel ao ecrã. A query de pesquisa e o pedido de permissão ficam aqui,
 * para sobreviverem ao loading e à rotação do ecrã.
 */
@Composable
fun WeatherRoute(viewModel: WeatherViewModel = viewModel()) {
    val context = LocalContext.current
//    val locationProvider = remember(context) { LocationProvider(context) }
    val state by viewModel.uiState.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }

    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

//    val permissionLauncher = rememberLauncherForActivityResult(
//        ActivityResultContracts.RequestMultiplePermissions()
//    ) { results ->
//        if (results.values.any { it }) {
//            viewModel.selectCurrentLocation(locationProvider)
//        } else {
//            viewModel.showDefaultCity()
//        }
//    }

//    val onUseMyLocation: () -> Unit = {
//        val hasPermission = locationPermissions.any {
//            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
//        }
//        if (hasPermission) {
//            viewModel.selectCurrentLocation(locationProvider)
//        } else {
//            permissionLauncher.launch(locationPermissions)
//        }
//    }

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
                query = newQuery
                if (newQuery.isBlank()) viewModel.clearSearch()
            },
            searchState = searchState,
            onSearch = { viewModel.search(query) },
            onCitySelected = { city ->
                query = ""
                viewModel.selectCity(city)
            },
//            onUseMyLocation = onUseMyLocation,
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
