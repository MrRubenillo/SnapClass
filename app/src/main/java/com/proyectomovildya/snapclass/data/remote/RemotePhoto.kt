package com.proyectomovildya.snapclass.data.remote

data class RemotePhoto(
    var id: String = "",           // ID único de Firestore
    val subjectId: String = "",    // A qué materia pertenece
    val uploaderId: String = "",   // Quién la subió (el UID del alumno)
    val uploaderName: String = "", // Nombre del alumno (para mostrar "Subido por Juan")
    val imageUrl: String = "",     // URL de descarga de Firebase Storage
    val timestamp: Long = System.currentTimeMillis(),

    // --- SISTEMA DE VOTACIÓN ---
    // Lista de UIDs de usuarios que han reportado esta foto.
    // Si la lista llega a tamaño 3 -> Se borra o se oculta.
    val reportIds: List<String> = emptyList()
) {
    // Función auxiliar para saber si la foto está "en peligro"
    fun isFlagged(): Boolean = reportIds.isNotEmpty()
}