package com.proyectomovildya.snapclass.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photo_notes")
data class PhotoNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val remotePhotoId: String, // <--- LA LLAVE: Conecta esta nota con la foto de Firebase

    val noteText: String,      // El contenido de tu apunte
    val colorHex: Long,        // Color de fondo de la notita (estilo Post-it)
    val fontSize: Int = 14     // Tamaño de letra personalizado
)