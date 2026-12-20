package com.example.dogbreedsgallery.data

import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.data.local.BreedLocalDataSource
import com.example.dogbreedsgallery.data.remote.BreedRemoteDataSource
import kotlinx.coroutines.flow.Flow

class BreedRepository(
    private val localDataSource: BreedLocalDataSource,
    private val remoteDataSource: BreedRemoteDataSource
) {
    fun getAllBreeds(): Flow<List<BreedEntity>> {
        return localDataSource.getAllBreeds()
    }

    fun getBreedById(id: Int): Flow<BreedEntity?> {
        return localDataSource.getBreedById(id)
    }

    fun getFavoriteBreeds(): Flow<List<BreedEntity>> {
        return localDataSource.getFavoriteBreeds()
    }

    suspend fun toggleFavorite(id: Int) {
        localDataSource.toggleFavorite(id)
    }

    suspend fun refreshBreeds(){
        val remoteBreeds = remoteDataSource.getBreeds()
        val breeds = mutableListOf<BreedEntity>()

        for (breed in remoteBreeds){
            breeds.add(
                BreedEntity(
                    id = breed.id,
                    name = breed.name,
                    temperament = breed.temperament.orEmpty(),
                    origin = breed.origin,
                    lifeSpan = breed.lifeSpan.orEmpty(),
                    description = when {
                        breed.description != null -> breed.description
                        breed.history != null -> breed.history
                        else -> breed.bredFor
                    },
                    imageUrl = breed.image?.url.orEmpty()
                )
            )
        }
        localDataSource.saveBreeds(breeds)
    }
    suspend fun getBreedImages(breedId: Int): List<String> {
        val images = remoteDataSource.getBreedImages(breedId)
        val urls = mutableListOf<String>()

        for (image in images) {
            val url = image.url

            if (!url.isNullOrBlank() && url !in urls) {
                urls.add(url)
            }
        }

        return urls
    }
}