package com.proyectomovildya.snapclass.ui.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.proyectomovildya.snapclass.data.local.ClassPhotoDao
import com.proyectomovildya.snapclass.model.ClassPhoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface FeedUiState {
    data object Loading : FeedUiState
    data class Success(val photos: List<ClassPhoto>) : FeedUiState
}

class ClassFeedViewModel(
    private val dao: ClassPhotoDao,
    private val className: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        loadPhotos()
    }

    private fun loadPhotos() {
        viewModelScope.launch {
            dao.getPhotosBySubject(className).collect { entities ->
                val photos = entities.map { entity ->
                    // --- LA CORRECCIÓN CLAVE ---
                    // Convertimos el Long a Int. Esto descarta bits basura y
                    // le dice a Compose: "Es un color ARGB estándar (sRGB)".
                    val colorInt = entity.userColorHex.toInt()

                    ClassPhoto(
                        id = entity.id,
                        url = entity.url,
                        userName = entity.userName,
                        userColor = Color(colorInt) // Usamos el constructor Color(Int)
                    )
                }
                _uiState.value = FeedUiState.Success(photos)
            }
        }
    }

    // Ya no necesitamos savePhoto aquí porque lo movimos al Main,
    // pero lo dejo vacío o puedes borrar la función si quieres.
    fun savePhoto(photoUri: String) {}
}

class ClassFeedViewModelFactory(
    private val dao: ClassPhotoDao,
    private val className: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClassFeedViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClassFeedViewModel(dao, className) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}