package com.proyectomovildya.snapclass.ui.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.proyectomovildya.snapclass.data.local.ClassPhotoDao
import com.proyectomovildya.snapclass.data.remote.RemoteSubject
import com.proyectomovildya.snapclass.model.Subject
import com.proyectomovildya.snapclass.ui.utils.AppIcons
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val photoDao: ClassPhotoDao
) : ViewModel() {

    private val db = Firebase.firestore
    private val auth = Firebase.auth

    private val firestoreSubjectsFlow: Flow<List<RemoteSubject>> = callbackFlow {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = db.collection("subjects")
            .whereArrayContains("studentIds", currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val remoteList = snapshot.documents.mapNotNull { doc ->
                        val subject = doc.toObject(RemoteSubject::class.java)
                        subject?.copy(id = doc.id)
                    }
                    trySend(remoteList)
                }
            }

        awaitClose { listener.remove() }
    }

    // Ahora mapeamos directamente los datos de Firebase (incluyendo el contador y adminId)
    val subjects: StateFlow<List<Subject>> = firestoreSubjectsFlow.map { remoteSubjects ->
        remoteSubjects.map { entity ->
            Subject(
                id = entity.id,
                name = entity.name,
                icon = AppIcons.getIcon(entity.iconName),
                color = Color(entity.colorHex),
                photoCount = entity.photoCount, // <--- Leemos el contador real
                adminId = entity.adminId        // <--- Guardamos quién es el jefe
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun createSubject(name: String, color: Long, iconName: String, onSuccess: () -> Unit, onError: () -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onError()
            return
        }

        val newSubject = RemoteSubject(
            name = name,
            colorHex = color,
            iconName = iconName,
            adminId = user.uid,
            studentIds = listOf(user.uid),
            photoCount = 0
        )

        db.collection("subjects")
            .add(newSubject)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError() }
    }

    fun deleteSubject(subject: Subject) {
        db.collection("subjects").document(subject.id).delete()
    }
}

class HomeViewModelFactory(
    private val photoDao: ClassPhotoDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(photoDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}