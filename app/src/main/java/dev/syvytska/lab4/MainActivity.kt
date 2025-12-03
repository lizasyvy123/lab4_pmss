package dev.syvytska.lab4

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    // База даних і DAO
    private lateinit var db: AppDatabase
    private lateinit var dao: WindDao

    // Елементи інтерфейсу
    private lateinit var tvCurrentSpeed: TextView
    private lateinit var tvStats: TextView
    private lateinit var chart: LineChart

    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var btnClear: Button
    private lateinit var btnLastHour: Button
    private lateinit var btnLastDay: Button
    private lateinit var btnLastWeek: Button

    // Чи зараз триває запис
    private var isRecording = false

    // Перелік можливих часових діапазонів
    private enum class TimeRange {
        HOUR, DAY, WEEK
    }

    // За замовчуванням показуємо останню годину
    private var currentRange: TimeRange = TimeRange.HOUR

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ініціалізація бази даних Room
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "wind_db"
        ).build()
        dao = db.windDao()

        initViews()
        setupChart()
        setupButtons()

        // При старті показуємо дані за останню годину (якщо вони є)
        refreshData()
    }

    // Пошук усіх елементів інтерфейсу
    private fun initViews() {
        tvCurrentSpeed = findViewById(R.id.tvCurrentSpeed)
        tvStats = findViewById(R.id.tvStats)
        chart = findViewById(R.id.chartWind)

        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        btnClear = findViewById(R.id.btnClear)
        btnLastHour = findViewById(R.id.btnLastHour)
        btnLastDay = findViewById(R.id.btnLastDay)
        btnLastWeek = findViewById(R.id.btnLastWeek)
    }

    // Налаштування вигляду графіка
    private fun setupChart() {
        chart.description.isEnabled = false
        chart.setPinchZoom(true) // Масштабування двома пальцями
        chart.axisRight.isEnabled = false // Приховуємо праву вісь
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
    }

    // Обробники натискань кнопок
    private fun setupButtons() {
        btnStart.setOnClickListener {
            if (!isRecording) {
                startRecording()
            }
        }

        btnStop.setOnClickListener {
            stopRecording()
        }

        btnClear.setOnClickListener {
            // Очищення всієї історії
            lifecycleScope.launch(Dispatchers.IO) {
                dao.clearAll()
                withContext(Dispatchers.Main) {
                    tvStats.text =
                        "Статистика: мін = -, макс = -, сер = -, кількість = 0"
                    chart.data = null
                    chart.invalidate()
                }
            }
        }

        // Перемикання часових діапазонів
        btnLastHour.setOnClickListener {
            currentRange = TimeRange.HOUR
            refreshData()
        }

        btnLastDay.setOnClickListener {
            currentRange = TimeRange.DAY
            refreshData()
        }

        btnLastWeek.setOnClickListener {
            currentRange = TimeRange.WEEK
            refreshData()
        }
    }

    // Запуск симуляції (генерація даних кожні N секунд)
    private fun startRecording() {
        isRecording = true

        lifecycleScope.launch(Dispatchers.IO) {
            while (isRecording) {
                val speed = generateWindSpeed() // Згенерована швидкість
                val now = System.currentTimeMillis()

                val entity = WindEntity(
                    timestamp = now,
                    speed = speed
                )

                // Запис у базу даних
                dao.insert(entity)

                // Видалення даних, старших за 24 години
                val dayAgo = now - 24 * 60 * 60 * 1000L
                dao.deleteOld(dayAgo)

                // Оновлення інтерфейсу
                withContext(Dispatchers.Main) {
                    tvCurrentSpeed.text =
                        "Поточна швидкість: %.2f м/с".format(speed)
                    refreshData()
                }

                // Інтервал запису (3 секунди)
                delay(3000L)
            }
        }
    }

    // Зупинка симуляції
    private fun stopRecording() {
        isRecording = false
    }

    // Генерація псевдовипадкової швидкості вітру 0–30 м/с
    private fun generateWindSpeed(): Float {
        return Random.nextDouble(0.0, 30.0).toFloat()
    }

    // Завантаження історичних даних з БД і оновлення графіка + статистики
    private fun refreshData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()

            // Визначаємо початок діапазону
            val from = when (currentRange) {
                TimeRange.HOUR -> now - 60 * 60 * 1000L          // Остання година
                TimeRange.DAY -> now - 24 * 60 * 60 * 1000L      // Остання доба
                TimeRange.WEEK -> now - 7 * 24 * 60 * 60 * 1000L // Останній тиждень
            }

            // Отримуємо дані з БД
            val data = dao.getAfter(from)

            // Перетворення у точки для графіка
            val entries = data.map {
                val x = (it.timestamp - from).toFloat() / 1000f // секунди від початку діапазону
                Entry(x, it.speed)
            }

            // Розрахунок статистики
            val statsText = if (data.isNotEmpty()) {
                val speeds = data.map { it.speed }
                val min = speeds.minOrNull() ?: 0f
                val max = speeds.maxOrNull() ?: 0f
                val avg = speeds.average()
                val count = speeds.size

                "Статистика: мін = %.2f, макс = %.2f, сер = %.2f м/с, кількість = %d"
                    .format(min, max, avg, count)
            } else {
                "Статистика: мін = -, макс = -, сер = -, кількість = 0"
            }

            withContext(Dispatchers.Main) {
                tvStats.text = statsText
                updateChart(entries)
            }
        }
    }

    // Оновлення графіка на екрані
    private fun updateChart(entries: List<Entry>) {
        if (entries.isEmpty()) {
            chart.data = null
            chart.invalidate()
            return
        }

        val dataSet = LineDataSet(entries, "Швидкість вітру (м/с)")
        dataSet.lineWidth = 2f
        dataSet.setDrawCircles(false) // Без кружечків на кожній точці
        dataSet.setDrawValues(false)  // Не показувати значення над точками

        val lineData = LineData(dataSet)
        chart.data = lineData
        chart.invalidate()
    }
}
