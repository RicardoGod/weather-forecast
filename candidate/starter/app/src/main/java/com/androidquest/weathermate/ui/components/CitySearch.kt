package com.androidquest.weathermate.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.androidquest.weathermate.domain.model.City
import com.androidquest.weathermate.ui.state.SearchUiState


/**
 * Campo de pesquisa, botão de localização e resultados. Não guarda estado:
 * recebe valores e devolve eventos.
 */
@Composable
fun CitySearch(
    query: String,
    onQueryChange: (String) -> Unit,
    searchState: SearchUiState,
    onSearch: () -> Unit,
    onCitySelected: (City) -> Unit,
    onUseMyLocation: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Pesquisar cidade") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = { onQueryChange("") },
                enabled = query.isNotEmpty()
            ) {
                Text("Limpar")
            }
        }

        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onSearch,
                enabled = query.isNotBlank()
            ) {
                Text("Pesquisar")
            }
            OutlinedButton(onClick = onUseMyLocation) {
                Text("Usar minha localização")
            }
        }

        when (searchState) {
            SearchUiState.Idle -> Unit

            SearchUiState.Searching -> CircularProgressIndicator(
                modifier = Modifier.padding(top = 12.dp)
            )

            is SearchUiState.Error -> Text(
                text = searchState.message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp)
            )

            is SearchUiState.Results -> {
                if (searchState.cities.isEmpty()) {
                    Text(
                        text = "Nenhuma cidade encontrada para \"$query\".",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                } else {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        searchState.cities.forEach { city ->
                            Text(
                                text = listOfNotNull(city.name, city.country).joinToString(", "),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCitySelected(city) }
                                    .padding(vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}