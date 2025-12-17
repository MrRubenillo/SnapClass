package com.proyectomovildya.snapclass.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,       // Ej: "Matemáticas"
    val colorHex: Long,     // Ej: 0xFF2563EB (Guardamos el color como número)
    val iconName: String    // Ej: "calculate" (Guardamos el nombre del icono para saber cuál pintar)
)