package com.proyectomovildya.snapclass.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ClassPhotoEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun classPhotoDao(): ClassPhotoDao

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
                    // .fallbackToDestructiveMigration() // Úsalo solo en desarrollo si cambias la tabla mucho
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}