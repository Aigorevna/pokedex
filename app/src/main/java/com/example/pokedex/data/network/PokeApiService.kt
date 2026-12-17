package com.example.pokedex.data.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokeApiService {
    @GET("pokemon")
    suspend fun getPokemonPage(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int
    ): PokemonListResponse

    @GET("pokemon/{name}/")
    suspend fun getPokemon(@Path("name") idOrName: String): PokemonDetailDto
}