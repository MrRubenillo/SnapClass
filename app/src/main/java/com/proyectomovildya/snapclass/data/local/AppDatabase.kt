package com.proyectomovildya.snapclass.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// 1. Agregamos SubjectEntity::class a las entities
// 2. Subimos la version a 4
@Database(entities = [ClassPhotoEntity::class, SubjectEntity::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun classPhotoDao(): ClassPhotoDao
    // 3. Agregamos el nuevo DAO
    abstract fun subjectDao(): SubjectDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "snapclass_database"
                )
                    .fallbackToDestructiveMigration() // Esto borrará los datos viejos para evitar errores
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}