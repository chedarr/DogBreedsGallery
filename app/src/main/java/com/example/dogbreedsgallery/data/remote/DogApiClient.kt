package com.example.dogbreedsgallery.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import com.example.dogbreedsgallery.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object DogApiClient {
    private const val BASE_URL = "https://api.thedogapi.com/v1/"

    private val moshi = Moshi.Builder()//настройка преобразования JSON
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()//создает http-клиент
        .addInterceptor { chain -> //API-ключ в заголовок каждого запроса
            val request = chain.request().newBuilder()
                .header("x-api-key", BuildConfig.DOG_API_KEY)
                .build()

            chain.proceed(request)
        }
        .build()

    val apiService: DogApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(DogApiService::class.java)
}