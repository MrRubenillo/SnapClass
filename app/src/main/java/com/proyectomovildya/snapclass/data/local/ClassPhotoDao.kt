package com.proyectomovildya.snapclass.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassPhotoDao {

    // --- OBTENER FOTOS POR ID DE MATERIA (String) ---
    // Corregimos para buscar por 'subjectId' (que ahora es String)
    @Query("SELECT * FROM class_photos WHERE subjectId = :subjectId ORDER BY id DESC")
    fun getPhotosBySubject(subjectId: String): Flow<List<ClassPhotoEntity>>

    // --- GUARDAR FOTO ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: ClassPhotoEntity)

    // --- BORRAR FOTO (Arreglado el error de 'url') ---
    // Cambiamos "url" por "uri" para que coincida con tu Entity
    @Query("DELETE FROM class_photos WHERE uri = :photoUri")
    suspend fun deletePhotoByUri(photoUri: String)

    // --- OBTENER TODAS ---
    @Query("SELECT * FROM class_photos")
    fun getAllPhotos(): Flow<List<ClassPhotoEntity>>
}