package com.proyectomovildya.snapclass.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.proyectomovildya.snapclass.data.local.ClassPhotoDao
import com.proyectomovildya.snapclass.model.ClassPhoto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map // <--- IMPORTANTE: Asegúrate de que este import esté aquí
import kotlinx.coroutines.flow.stateIn

sealed class FeedUiState {
    object Loading : FeedUiState()
    data class Success(val photos: List<ClassPhoto>) : FeedUiState()
}

class ClassFeedViewModel(
    private val subjectId: String
) : ViewModel() {

    private val db = Firebase.firestore

    // 1. Escuchamos Firestore en tiempo real
    private val firestoreFlow: Flow<List<ClassPhoto>> = callbackFlow {
        val listener = db.collection("subjects")
            .document(subjectId)
            .collection("photos")
            .orderBy("dateAdded", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val photos = snapshot.documents.map { doc ->
                        ClassPhoto(
                            id = 0,
                            url = doc.getString("url") ?: "",
                            userName = doc.getString("userName") ?: "Anónimo",
                            userId = doc.getString("userId") ?: "",
                            userColor = doc.getLong("userColorHex") ?: 0xFF000000,
                            userPhotoUrl = doc.getString("userPhotoUrl")
                        )
                    }
                    trySend(photos)
                }
            }
        awaitClose { listener.remove() }
    }

    // 2. Convertimos la lista de fotos en un Estado para la UI (Loading / Success)
    // ESTA ES LA PARTE QUE CORREGIMOS 👇
    val uiState: StateFlow<FeedUiState> = firestoreFlow
        .map { photos ->
            FeedUiState.Success(photos)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FeedUiState.Loading
        )
}

class ClassFeedViewModelFactory(
    private val dao: ClassPhotoDao,
    private val subjectId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClassFeedViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClassFeedViewModel(subjectId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}