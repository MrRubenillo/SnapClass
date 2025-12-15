package com.proyectomovildya.snapclass.model

import androidx.compose.ui.graphics.Color

data class ClassPhoto(
    val id: Int,
    val url: String,       // URL de la imagen
    val userName: String,  // Nombre del usuario (ej. "Sarah M.")
    val userColor: Color   // Color del avatar (tipo Color de Compose)
)