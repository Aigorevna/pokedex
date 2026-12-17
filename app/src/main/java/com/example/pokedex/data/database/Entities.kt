package com.example.pokedex.data.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "pokemon_list")
data class PokemonListEntity(
    @PrimaryKey val name: String,
    val url: String,
    val pageOffset: Int
)

@Entity(tableName = "pokemon_detail")
data class PokemonDetailEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val spriteUrl: String?,
    val types: String,
    val statsJson: String,
    val height: Int,
    val weight: Int,
    val cachedAt: Long
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val pokemonId: Int,
    val name: String,
    val spriteUrl: String?,
    val addedAt: Long
)