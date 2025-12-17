package com.proyectomovildya.snapclass.model

data class ClassPhoto(
    val id: Int,
    val url: String,
    val userName: String,
    val userId: String,
    val userColor: Long,
    val userPhotoUrl: String? = null // <--- ¡NUEVO CAMPO! (Puede ser nulo)
)