package com.androidquest.weathermate.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.androidquest.weathermate.domain.model.City
import com.androidquest.weathermate.ui.theme.CardColor

/**
 * Aba de favoritos. Tocar numa cidade é tratado por quem chama (a rota),
 * que troca para a tela inicial e carrega os detalhes.
 */
@Composable
fun FavoritesScreen(
    favorites: List<City>,
    onSelect: (City) -> Unit,
    onRemove: (City) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Favoritos",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        if (favorites.isEmpty()) {
            item {
                Text(
                    text = "Nenhum favorito ainda. Toque no coração na tela inicial para salvar uma cidade.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            items(
                items = favorites,
                key = { city -> "${city.latitude},${city.longitude}" }
            ) { city ->
                FavoriteCard(
                    city = city,
                    onSelect = onSelect,
                    onRemove = onRemove
                )
            }
        }
    }
}

@Composable
private fun FavoriteCard(
    city: City,
    onSelect: (City) -> Unit,
    onRemove: (City) -> Unit
) {
    Card(
        onClick = { onSelect(city) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium
                )
                city.country?.let { country ->
                    Text(
                        text = country,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            TextButton(onClick = { onRemove(city) }) {
                Text("Remover")
            }
        }
    }
}
