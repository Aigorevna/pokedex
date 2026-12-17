package com.example.pokedex

import android.app.Application
import com.example.pokedex.data.database.AppDatabase
import com.example.pokedex.data.network.NetworkModule
import com.example.pokedex.data.repository.PokemonRepository

class PokedexApplication : Application() {

    val repository: PokemonRepository by lazy {
        val db = AppDatabase.getDatabase(this)
        PokemonRepository(
            api = NetworkModule.api,
            listDao = db.listDao(),
            detailDao = db.detailDao(),
            favDao = db.favoriteDao()
        )
    }
}