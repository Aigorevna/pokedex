package com.example.pokedex.data.network
import com.google.gson.annotations.SerializedName
data class PokemonListResponse(val count: Int, val results: List<PokemonRefDto>)
data class PokemonRefDto(val name: String, val url: String)

data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: SpritesDto,
    val types: List<TypeSlotDto>,
    val stats: List<StatSlotDto>
)
data class SpritesDto(@SerializedName("front_default") val frontDefault: String?)
data class TypeSlotDto(val slot: Int, val type: NamedDto)
data class StatSlotDto(@SerializedName("base_stat") val baseStat: Int, val stat: NamedDto)
data class NamedDto(val name: String)