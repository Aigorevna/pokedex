package com.example.pokedex.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokedex.data.database.PokemonListEntity
import com.example.pokedex.data.repository.DetailResult
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.screens.ScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListViewModel(private val repo: PokemonRepository) : ViewModel() {

    val items: StateFlow<List<PokemonListEntity>> = repo.list.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _state = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val state: StateFlow<ScreenState> = _state.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private var offset = 0

    init {
        loadPage()
    }

    fun loadPage() {
        viewModelScope.launch {
            _state.value = ScreenState.Loading
            try {
                repo.getListPage(offset)
                _state.value = ScreenState.Content
            } catch (e: Exception) {
                _state.value = if (items.value.isNotEmpty()) ScreenState.Content
                else ScreenState.Error("Не удалось загрузить список")
            }
        }
    }

    fun loadNext() {
        offset += repo.pageSize
        loadPage()
    }

    fun search(name: String, onFound: (String) -> Unit) {
        if (name.isBlank()) return
        viewModelScope.launch {
            when (val r = repo.getDetail(name)) {
                is DetailResult.Success -> {
                    _searchError.value = null
                    onFound(r.item.name)
                }
                DetailResult.NotFound -> _searchError.value = "Покемон не найден"
                is DetailResult.Failure -> _searchError.value = r.message
            }
        }
    }

    companion object {
        fun factory(repo: PokemonRepository) = viewModelFactory {
            initializer { ListViewModel(repo) }
        }
    }
}