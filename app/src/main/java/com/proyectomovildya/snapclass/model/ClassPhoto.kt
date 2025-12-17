package com.proyectomovildya.snapclass.model

data class ClassPhoto(
    val id: String = "", // <--- CAMBIO: Ahora es String para guardar el ID de Firestore
    val url: String = "",
    val userName: String = "",
    val userId: String = "",
    val userColor: Long = 0xFF000000,
    val userPhotoUrl: String? = null
)