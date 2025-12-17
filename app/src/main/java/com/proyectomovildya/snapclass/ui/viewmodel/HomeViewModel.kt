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
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val photoDao: ClassPhotoDao
) : ViewModel() {

    private val db = Firebase.firestore
    private val auth = Firebase.auth

    // 1. Escuchar a FIREBASE
    private val firestoreSubjectsFlow: Flow<List<RemoteSubject>> = callbackFlow {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        // CORRECCIÓN 1: Buscamos por "adminId", no por "userId"
        val listener = db.collection("subjects")
            .whereEqualTo("adminId", currentUser.uid)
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

    // 2. Combinar Nube + Local
    val subjects: StateFlow<List<Subject>> = combine(
        firestoreSubjectsFlow,
        photoDao.getAllPhotos()
    ) { remoteSubjects, photoEntities ->

        remoteSubjects.map { entity ->
            // CORRECCIÓN 2: Contamos comparando IDs (más seguro)
            // Antes: it.subjectName == entity.name
            val count = photoEntities.count { it.subjectId == entity.id }

            Subject(
                id = entity.id,
                name = entity.name,
                icon = AppIcons.getIcon(entity.iconName),
                color = Color(entity.colorHex),
                photoCount = count
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // 3. Crear Materia
    fun createSubject(name: String, color: Long, iconName: String, onSuccess: () -> Unit, onError: () -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onError()
            return
        }

        val currentList = subjects.value
        val exists = currentList.any { it.name.equals(name, ignoreCase = true) }

        if (exists) {
            onError()
        } else {
            // CORRECCIÓN 3: Usamos 'adminId' en lugar de 'userId'
            val newSubject = RemoteSubject(
                name = name,
                colorHex = color,
                iconName = iconName,
                adminId = user.uid // <--- Aquí estaba el error rojo
            )

            db.collection("subjects")
                .add(newSubject)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError() }
        }
    }

    fun deleteSubject(subject: Subject) {
        db.collection("subjects").document(subject.id).delete()
    }

    fun joinSubject(classId: String, className: String) {
        // TODO: Aquí guardaríamos la suscripción en Firebase en la versión 2.0
        // Por ahora, solo imprimimos para confirmar que funciona el escáner
        println("¡UNIDO EXITOSAMENTE! Clase: $className, ID: $classId")
    }
}

// Factoría (Sin cambios, solo para referencia)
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