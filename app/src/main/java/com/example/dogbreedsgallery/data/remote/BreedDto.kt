package com.example.dogbreedsgallery.data.remote

import com.squareup.moshi.Json

data class BreedDto(
    val id: Int,
    val name: String,
    val temperament: String? = null,
    val origin: String? = null,
    val image: DogImageDto? = null,
    val description: String? = null,
    val history: String? = null,

    @Json(name = "life_span")
    val lifeSpan: String? = null,
    @Json(name = "bred_for")
    val bredFor: String? = null,
    @Json(name = "reference_image_id")
    val referenceImageId: String? = null,

)