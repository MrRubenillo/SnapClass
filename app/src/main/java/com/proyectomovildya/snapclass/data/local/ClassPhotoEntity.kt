package com.proyectomovildya.snapclass.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "class_photos")
data class ClassPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uri: String,
    val dateAdded: Long,
    val subjectId: String,

    val userName: String,
    val userId: String, // <--- ¡AGREGA ESTA LÍNEA! (Sin esto no hay seguridad)

    val userColorHex: Long,
    val userPhotoUrl: String? = null
)