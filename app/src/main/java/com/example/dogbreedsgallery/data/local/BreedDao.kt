package com.example.dogbreedsgallery.data.local

import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import androidx.room.Dao

@Dao
interface BreedDao {
    @Upsert
    suspend fun upsertBreeds(breeds: List<BreedEntity>) //добавляем и обновляем породы

    @Query("SELECT * FROM breeds ORDER BY name")
    fun getAllBreeds(): Flow<List<BreedEntity>> //каталог

    @Query("SELECT * FROM breeds WHERE id = :id")
    fun getBreedById(id: Int): Flow<BreedEntity?> //поиск конкретной породы

    @Query("SELECT * FROM breeds WHERE isFavorite = 1 ORDER BY name")
    fun getFavoriteBreeds(): Flow<List<BreedEntity>> //избранные породы

    @Query("SELECT id FROM breeds WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<Int> //получение id избранных для сохранения лайков при обновлении кэша

    @Query("UPDATE breeds SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int) //добавление в избранное и удаление


}