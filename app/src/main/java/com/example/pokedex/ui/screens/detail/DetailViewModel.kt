package com.example.pokedex.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.data.repository.DetailResult
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.screens.ScreenState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repo: PokemonRepository,
    private val name: String
) : ViewModel() {

    private val _state = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val state: StateFlow<ScreenState> = _state.asStateFlow()

    private val _detail = MutableStateFlow<PokemonDetailEntity?>(null)
    val detail: StateFlow<PokemonDetailEntity?> = _detail.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val isFavorite: StateFlow<Boolean> = _detail
        .flatMapLatest { d -> if (d == null) flowOf(false) else repo.isFavorite(d.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = ScreenState.Loading
            when (val r = repo.getDetail(name)) {
                is DetailResult.Success -> {
                    _detail.value = r.item
                    _state.value = ScreenState.Content
                }
                DetailResult.NotFound -> _state.value = ScreenState.Error("Не найдено")
                is DetailResult.Failure -> _state.value = ScreenState.Error(r.message)
            }
        }
    }

    fun toggleFavorite() {
        val d = _detail.value ?: return
        viewModelScope.launch {
            repo.toggleFavorite(d, isFavorite.value)
        }
    }

    companion object {
        fun factory(repo: PokemonRepository, name: String) = viewModelFactory {
            initializer { DetailViewModel(repo, name) }
        }
    }
}