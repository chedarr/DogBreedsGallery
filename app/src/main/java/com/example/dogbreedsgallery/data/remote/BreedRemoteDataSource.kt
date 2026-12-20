package com.example.dogbreedsgallery.data.remote


class BreedRemoteDataSource(private val apiService: DogApiService) {
    suspend fun getBreeds(): List<BreedDto>{
        return apiService.getBreeds()
    }

    suspend fun getBreedImages(breedId: Int): List<DogImageDto>{
        return apiService.getBreedImages(breedId)
    }
}