package com.example.dogbreedsgallery.data.local


import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class BreedLocalDataSource(private val database: BreedDatabase) {
    private val breedDao = database.breedDao()

    fun getAllBreeds(): Flow<List<BreedEntity>> {
        return breedDao.getAllBreeds()
    }

    fun getBreedById(id: Int): Flow<BreedEntity?> {
        return breedDao.getBreedById(id)
    }

    fun getFavoriteBreeds(): Flow<List<BreedEntity>> {
        return breedDao.getFavoriteBreeds()
    }

    suspend fun toggleFavorite(id: Int) {
        breedDao.toggleFavorite(id)
    }

    suspend fun saveBreeds(breeds: List<BreedEntity>) {
        database.withTransaction {
            val favoriteIds = breedDao.getFavoriteIds()
            val updatedBreeds = mutableListOf<BreedEntity>()

            for (breed in breeds) {
                updatedBreeds.add(
                    breed.copy(isFavorite = breed.id in favoriteIds) //создание копии объекта с отметкой
                )
            }

            breedDao.upsertBreeds(updatedBreeds) //сохраняем обновленный каталог
        }
    }
}