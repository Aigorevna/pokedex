package com.example.pokedex.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonListDao {
    @Query("SELECT * FROM pokemon_list ORDER BY pageOffset, rowid")
    fun observeAll(): Flow<List<PokemonListEntity>>

    @Query("SELECT COUNT(*) FROM pokemon_list WHERE pageOffset = :offset")
    suspend fun countForPage(offset: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PokemonListEntity>)
}

@Dao
interface PokemonDetailDao {
    @Query("SELECT * FROM pokemon_detail WHERE id = :id")
    suspend fun getById(id: Int): PokemonDetailEntity?

    @Query("SELECT * FROM pokemon_detail WHERE name = :name")
    suspend fun getByName(name: String): PokemonDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PokemonDetailEntity)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE pokemonId = :id)")
    fun isFavorite(id: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE pokemonId = :id")
    suspend fun deleteById(id: Int)
}