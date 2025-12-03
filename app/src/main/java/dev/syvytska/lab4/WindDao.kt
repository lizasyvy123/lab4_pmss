package dev.syvytska.lab4

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

// DAO – інтерфейс для доступу до таблиці wind_data
@Dao
interface WindDao {

    @Insert
    suspend fun insert(data: WindEntity) // Додати один запис до БД

    @Query("SELECT * FROM wind_data WHERE timestamp > :from ORDER BY timestamp ASC")
    suspend fun getAfter(from: Long): List<WindEntity> // Отримати записи після вказаного часу

    @Query("DELETE FROM wind_data WHERE timestamp < :before")
    suspend fun deleteOld(before: Long) // Видалити старі записи (старші за before)

    @Query("DELETE FROM wind_data")
    suspend fun clearAll() // Очистити всю таблицю
}
