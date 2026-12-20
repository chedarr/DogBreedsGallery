package com.example.dogbreedsgallery

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable //общий каталог пород
data object CatalogScreen : NavKey

@Serializable //подробности о породе и галерея
data class DetailsScreen(val breedId: Int) : NavKey

@Serializable //избранные
data object FavoritesScreen : NavKey