package com.proyectomovildya.snapclass.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassPhotoDao {

    // Obtener fotos de una materia específica (en tiempo real con Flow)
    @Query("SELECT * FROM class_photos WHERE subjectName = :subjectName ORDER BY id DESC")
    fun getPhotosBySubject(subjectName: String): Flow<List<ClassPhotoEntity>>

    // Insertar una nueva foto
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: ClassPhotoEntity)

    // Borrar todo (útil para limpiar caché si cierras sesión)
    @Query("DELETE FROM class_photos")
    suspend fun clearAll()
}