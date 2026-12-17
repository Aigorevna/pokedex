package com.example.pokedex.ui.screens.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.pokedex.PokedexApplication
import com.example.pokedex.data.database.FavoriteEntity

@Composable
fun FavoritesRoute(onOpen: (String) -> Unit, onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext as PokedexApplication
    val vm: FavoriteViewModel = viewModel(factory = FavoriteViewModel.factory(app.repository))
    val favorites by vm.favorites.collectAsStateWithLifecycle()

    FavoritesScreen(
        favorites = favorites,
        onOpen = onOpen,
        onRemove = vm::remove,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favorites: List<FavoriteEntity>,
    onOpen: (String) -> Unit,
    onRemove: (Int) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Избранное") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (favorites.isEmpty()) {
            Box(
                Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Пока ничего нет")
            }
        } else {
            LazyColumn(Modifier.padding(padding)) {
                items(favorites, key = { it.pokemonId }) { f ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(f.name) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = f.spriteUrl,
                            contentDescription = f.name,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            f.name.replaceFirstChar { it.uppercase() },
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        )
                        IconButton(onClick = { onRemove(f.pokemonId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}