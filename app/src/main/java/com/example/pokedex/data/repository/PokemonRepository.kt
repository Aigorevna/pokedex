package com.example.pokedex.data.repository

import com.example.pokedex.data.database.FavoriteDao
import com.example.pokedex.data.database.FavoriteEntity
import com.example.pokedex.data.database.PokemonDetailDao
import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.data.database.PokemonListDao
import com.example.pokedex.data.database.PokemonListEntity
import com.example.pokedex.data.network.PokeApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

sealed class DetailResult {
    data class Success(
        val item: PokemonDetailEntity,
        val fromCache: Boolean
    ) : DetailResult()

    data object NotFound : DetailResult()

    data class Failure(val message: String) : DetailResult()
}

class PokemonRepository(
    private val api: PokeApiService,
    private val listDao: PokemonListDao,
    private val detailDao: PokemonDetailDao,
    private val favDao: FavoriteDao
) {
    private val gson = Gson()
    val pageSize = 20

    // Список (кеш по страницам)
    val list: Flow<List<PokemonListEntity>> = listDao.observeAll()

    suspend fun getListPage(offset: Int) {
        if (listDao.countForPage(offset) > 0) return
        val response = api.getPokemonPage(limit = pageSize, offset = offset)
        listDao.insertAll(
            response.results.map {
                PokemonListEntity(
                    name = it.name,
                    url = it.url,
                    pageOffset = offset
                )
            }
        )
    }

    // Детали (network-first)
    suspend fun getDetail(idOrName: String): DetailResult {
        val key = idOrName.trim().lowercase()
        return try {
            val entity = api.getPokemon(key).toEntity(gson)
            detailDao.insert(entity)
            DetailResult.Success(entity, fromCache = false)
        } catch (e: HttpException) {
            if (e.code() == 404) DetailResult.NotFound
            else fromCache(key, "Ошибка сервера: ${e.code()}")
        } catch (e: IOException) {
            fromCache(key, "Нет соединения")
        }
    }

    private suspend fun fromCache(key: String, message: String): DetailResult {
        val cached = key.toIntOrNull()?.let { detailDao.getById(it) }
            ?: detailDao.getByName(key)
        return if (cached != null) DetailResult.Success(cached, fromCache = true)
        else DetailResult.Failure(message)
    }

    // Избранное (только Room)
    fun observeFavorites(): Flow<List<FavoriteEntity>> = favDao.observeAll()

    fun isFavorite(id: Int): Flow<Boolean> = favDao.isFavorite(id)

    suspend fun toggleFavorite(detail: PokemonDetailEntity, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            favDao.deleteById(detail.id)
        } else {
            favDao.insert(
                FavoriteEntity(
                    pokemonId = detail.id,
                    name = detail.name,
                    spriteUrl = detail.spriteUrl,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeFavorite(id: Int) = favDao.deleteById(id)
}