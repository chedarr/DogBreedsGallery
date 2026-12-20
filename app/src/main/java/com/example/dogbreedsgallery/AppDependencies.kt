package com.example.dogbreedsgallery

import android.content.Context
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.data.local.BreedDatabase
import com.example.dogbreedsgallery.data.local.BreedLocalDataSource
import com.example.dogbreedsgallery.data.remote.BreedRemoteDataSource
import com.example.dogbreedsgallery.data.remote.DogApiClient


object AppDependencies {
    private var repository: BreedRepository? = null

    fun getRepository(context: Context): BreedRepository {
        synchronized(this) {
            var instance = repository

            if (instance == null) {
                val database = BreedDatabase.getInstance(context)

                val localDataSource = BreedLocalDataSource(database)
                val remoteDataSource = BreedRemoteDataSource(
                    DogApiClient.apiService
                )

                instance = BreedRepository(
                    localDataSource,
                    remoteDataSource
                )
                repository = instance
            }
            return instance
        }
    }
}