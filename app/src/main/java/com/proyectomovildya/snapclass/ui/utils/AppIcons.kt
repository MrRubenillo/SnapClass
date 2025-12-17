package com.proyectomovildya.snapclass.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

// Objeto para manejar los iconos disponibles en la app
object AppIcons {
    // Lista de iconos para elegir
    val availableIcons = listOf(
        "folder" to Icons.Default.Folder,          // Default
        "math" to Icons.Default.Calculate,         // Calculadora
        "book" to Icons.Default.MenuBook,          // Libro
        "code" to Icons.Default.Code,              // Código
        "science" to Icons.Default.Science,        // Ciencia/Matraz
        "art" to Icons.Default.Palette,            // Arte
        "music" to Icons.Default.MusicNote,        // Música
        "world" to Icons.Default.Public,           // Mundo/Geografía
        "star" to Icons.Default.Star,              // Favorito
        "sport" to Icons.Default.SportsSoccer,     // Deportes
        "coffee" to Icons.Default.LocalCafe,       // Break
        "idea" to Icons.Default.Lightbulb          // Ideas
    )

    // Función para obtener el icono según su nombre (String -> ImageVector)
    fun getIcon(name: String): ImageVector {
        return availableIcons.find { it.first == name }?.second ?: Icons.Default.Folder
    }
}