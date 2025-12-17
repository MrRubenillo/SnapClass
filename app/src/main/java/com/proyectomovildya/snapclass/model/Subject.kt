package com.proyectomovildya.snapclass.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Subject(
    val id: String,
    val name: String,
    val icon: ImageVector, // El icono (ej: Libro, Calculadora)
    val color: Color,      // El color de fondo (ej: Azul, Rojo)
    val photoCount: Int    // "24 photos"
)