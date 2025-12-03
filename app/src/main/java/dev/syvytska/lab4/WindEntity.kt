package dev.syvytska.lab4

import androidx.room.Entity
import androidx.room.PrimaryKey

// Сутність таблиці у базі даних — один запис швидкості вітру
@Entity(tableName = "wind_data")
data class WindEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Автоматичний номер запису

    val timestamp: Long, // Час запису у мілісекундах
    val speed: Float, // Швидкість вітру у м/с

    val type: String = "WIND" // Тип вимірювання (не змінюємо)
)