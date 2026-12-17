package com.example.pokedex.ui.screens.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pokedex.PokedexApplication
import com.example.pokedex.data.database.PokemonListEntity
import com.example.pokedex.ui.screens.ScreenState

@Composable
fun ListRoute(onOpen: (String) -> Unit, onFavorites: () -> Unit) {
    val app = LocalContext.current.applicationContext as PokedexApplication
    val vm: ListViewModel = viewModel(factory = ListViewModel.factory(app.repository))

    val pokemon by vm.items.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()
    val searchError by vm.searchError.collectAsStateWithLifecycle()

    ListScreen(
        pokemon = pokemon,
        state = state,
        searchError = searchError,
        onSearch = { q -> vm.search(q, onOpen) },
        onOpen = onOpen,
        onLoadMore = vm::loadNext,
        onRetry = vm::loadPage,
        onFavorites = onFavorites
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    pokemon: List<PokemonListEntity>,
    state: ScreenState,
    searchError: String?,
    onSearch: (String) -> Unit,
    onOpen: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onFavorites: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Покедекс") },
                actions = {
                    IconButton(onClick = onFavorites) {
                        Icon(Icons.Default.Favorite, contentDescription = "Избранное")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Поиск по имени") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = { onSearch(query) }) { Text("Найти") }
            }
            if (searchError != null) {
                Text(searchError, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))

            if (state is ScreenState.Error && pokemon.isEmpty()) {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.message)
                    Button(onClick = onRetry) { Text("Повторить") }
                }
            } else if (state is ScreenState.Loading && pokemon.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(pokemon, key = { it.name }) { p ->
                        Text(
                            text = p.name.replaceFirstChar { it.uppercase() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpen(p.name) }
                                .padding(vertical = 14.dp)
                        )
                        HorizontalDivider()
                    }
                    item {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state is ScreenState.Loading) {
                                CircularProgressIndicator()
                            } else {
                                Button(onClick = onLoadMore) { Text("Загрузить ещё") }
                            }
                        }
                    }
                }
            }
        }
    }
}