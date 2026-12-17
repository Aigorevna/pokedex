package com.example.pokedex.data.repository

import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.data.network.PokemonDetailDto
import com.google.gson.Gson

fun PokemonDetailDto.toEntity(gson: Gson): PokemonDetailEntity =
    PokemonDetailEntity(
        id = id,
        name = name,
        spriteUrl = sprites.frontDefault,
        types = types.joinToString(",") { it.type.name },
        statsJson = gson.toJson(stats.associate { it.stat.name to it.baseStat }),
        height = height,
        weight = weight,
        cachedAt = System.currentTimeMillis()
    )