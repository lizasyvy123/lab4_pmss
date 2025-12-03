package dev.syvytska.lab4

import androidx.room.Database
import androidx.room.RoomDatabase

// Головний клас бази даних Room
@Database(
    entities = [WindEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Метод для отримання DAO
    abstract fun windDao(): WindDao
}
