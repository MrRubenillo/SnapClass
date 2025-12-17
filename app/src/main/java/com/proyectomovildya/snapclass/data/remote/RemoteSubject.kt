package com.proyectomovildya.snapclass.data.remote

data class RemoteSubject(
    var id: String = "",          // ID único de Firestore (ej. "MATE-2025")
    val name: String = "",        // Nombre de la materia
    val adminId: String = "",     // UID del Profesor/Admin (¡Vital para permisos!)
    val colorHex: Long = 0,       // Color visual
    val iconName: String = "",    // Nombre del icono
    val createdDate: Long = System.currentTimeMillis() // Para ordenar por fecha
)