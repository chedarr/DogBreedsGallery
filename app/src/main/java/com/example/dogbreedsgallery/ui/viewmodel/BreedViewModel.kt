package com.example.dogbreedsgallery.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.data.local.BreedEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class BreedViewModel(private val repository: BreedRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    private val _allBreeds = MutableStateFlow<List<BreedEntity>>(emptyList())
    val allBreeds = _allBreeds.asStateFlow()

    private val _filteredBreeds = MutableStateFlow<List<BreedEntity>>(emptyList())
    val filteredBreeds = _filteredBreeds.asStateFlow()

    val favoriteBreeds = repository.getFavoriteBreeds()
    private val _breedImages = MutableStateFlow<List<String>>(emptyList())
    val breedImages = _breedImages.asStateFlow()

    private var galleryJob: Job? = null

    init {
        viewModelScope.launch {
            repository.getAllBreeds().collect {
                _allBreeds.value = it
                filterBreeds()
            }
        }

        refreshBreeds()
    }

    fun updateSearchQuery(query: String) { //изменение запроса в поисковике
        _searchQuery.value = query
        filterBreeds()
    }

    private fun filterBreeds() { //фильтр по названию пород
        val result = mutableListOf<BreedEntity>()
        val query = _searchQuery.value.trim()

        for (breed in _allBreeds.value) {
            if (breed.name.contains(query, ignoreCase = true)) {
                result.add(breed)
            }
        }

        _filteredBreeds.value = result
    }

    fun refreshBreeds() { //обновление каталога
        if (_isLoading.value) return

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                repository.refreshBreeds()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val message = "Не удалось обновить каталог. Проверьте подключение к интернету."
                _errorMessage.value = message
                _events.emit(message)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite(id: Int) { //добавление или удаление породы из избранного
        viewModelScope.launch {
            try {
                repository.toggleFavorite(id)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _events.emit("Не удалось изменить избранное")
            }
        }
    }

    fun getBreedById(id: Int): Flow<BreedEntity?> {
        return repository.getBreedById(id)
    }

    fun loadBreedImages(breedId: Int) {
        galleryJob?.cancel()
        _breedImages.value = emptyList()

        galleryJob = viewModelScope.launch {
            try {
                _breedImages.value = repository.getBreedImages(breedId)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _events.emit("Не удалось загрузить фотографии")
            }
        }
    }
}