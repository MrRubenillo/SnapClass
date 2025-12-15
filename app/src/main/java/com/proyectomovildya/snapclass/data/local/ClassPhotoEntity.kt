package com.proyectomovildya.snapclass.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "class_photos")
data class ClassPhotoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val subjectName: String, // "Matemáticas", "Historia" (Para filtrar por clase)
    val url: String,         // URL de Firebase o ruta local del archivo
    val userName: String,    // Quién subió la foto
    val userColorHex: Long   // Guardamos el color como número (Long) porque Room no guarda tipos Color
)