package com.example.pokedex.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.pokedex.PokedexApplication
import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.ui.screens.ScreenState
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Composable
fun DetailRoute(name: String, onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext as PokedexApplication
    val vm: DetailViewModel = viewModel(
        key = name,
        factory = DetailViewModel.factory(app.repository, name)
    )

    val state by vm.state.collectAsStateWithLifecycle()
    val detail by vm.detail.collectAsStateWithLifecycle()
    val isFavorite by vm.isFavorite.collectAsStateWithLifecycle()

    DetailScreen(
        title = name,
        state = state,
        detail = detail,
        isFavorite = isFavorite,
        onToggleFavorite = vm::toggleFavorite,
        onRetry = vm::load,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    title: String,
    state: ScreenState,
    detail: PokemonDetailEntity?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title.replaceFirstChar { it.uppercase() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                ScreenState.Loading -> CircularProgressIndicator()
                is ScreenState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message)
                    Button(onClick = onRetry) { Text("Повторить") }
                }
                ScreenState.Content -> {
                    if (detail != null) {
                        DetailContent(detail, isFavorite, onToggleFavorite)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailContent(
    d: PokemonDetailEntity,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    val stats: Map<String, Int> = remember(d.statsJson) {
        val type = object : TypeToken<Map<String, Int>>() {}.type
        Gson().fromJson(d.statsJson, type)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = d.spriteUrl,
            contentDescription = d.name,
            modifier = Modifier.size(160.dp)
        )
        Text(
            d.name.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.headlineMedium
        )
        Text("Типы: ${d.types.replace(",", ", ")}")
        Text("Рост: ${d.height / 10.0} м, вес: ${d.weight / 10.0} кг")

        Spacer(Modifier.height(12.dp))
        stats.forEach { (stat, value) ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stat)
                Text(value.toString())
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = onToggleFavorite) {
            Text(if (isFavorite) "Убрать из избранного" else "В избранное")
        }
    }
}