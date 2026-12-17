package com.example.pokedex.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokedex.data.database.FavoriteEntity
import com.example.pokedex.data.repository.PokemonRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoriteViewModel(private val repo: PokemonRepository) : ViewModel() {

    val favorites: StateFlow<List<FavoriteEntity>> = repo.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun remove(id: Int) {
        viewModelScope.launch { repo.removeFavorite(id) }
    }

    companion object {
        fun factory(repo: PokemonRepository) = viewModelFactory {
            initializer { FavoriteViewModel(repo) }
        }
    }
}