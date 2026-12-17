package com.example.pokedex.ui.screens

sealed interface ScreenState {
    data object Loading : ScreenState
    data object Content : ScreenState
    data class Error(val message: String) : ScreenState
}