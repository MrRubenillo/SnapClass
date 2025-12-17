package com.proyectomovildya.snapclass.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Subject(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val photoCount: Int,
    val adminId: String // <--- NUEVO CAMPO IMPORTANTE
)