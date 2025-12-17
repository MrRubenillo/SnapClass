package com.proyectomovildya.snapclass.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    // Obtener todas las materias para el HomeDashboard
    @Query("SELECT * FROM subjects ORDER BY id DESC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    // Insertar una nueva materia
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity)

    // (Opcional) Borrar una materia
    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubject(subjectId: Int)
}