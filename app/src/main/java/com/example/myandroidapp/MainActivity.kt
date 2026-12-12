package com.example.myandroidapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null
    private lateinit var snowView: SnowView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        snowView = SnowView(this)
        setContentView(snowView)
    }

    override fun onResume() {
        super.onResume()
        gyroscope?.let {
            sensorManager.registerListener(snowView, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(snowView)
    }
}

private data class Snowflake(
    var x: Float,
    var y: Float,
    var radius: Float,
    var fallSpeed: Float,
    var vx: Float,
    var vy: Float,
    var alpha: Int
)

class SnowView(context: Context) : View(context), SensorEventListener {

    private val snowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private var bgBitmap: Bitmap? = null
    private val screenRect = Rect()
    private val snowflakes = mutableListOf<Snowflake>()
    private val snowCount = 70

    // Текущее воздействие гироскопа (сглаженное)
    private var gyroWindX = 0f
    private var gyroShakeBoost = 0f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        screenRect.set(0, 0, w, h)

        // Загружаем и подгоняем фоновую картинку под размер экрана
        if (bgBitmap == null) {
            val raw = BitmapFactory.decodeResource(resources, R.drawable.pong_bg)
            bgBitmap = Bitmap.createScaledBitmap(raw, w, h, true)
            if (raw != bgBitmap) raw.recycle()
        }

        // Создаем снежинки при первой инициализации размеров экрана
        if (snowflakes.isEmpty()) {
            repeat(snowCount) {
                snowflakes.add(createSnowflake(w, h, randomY = true))
            }
        }
    }

    private fun createSnowflake(w: Int, h: Int, randomY: Boolean): Snowflake {
        val radius = Random.nextFloat() * 8f + 4f // размер от 4 до 12 px
        val fallSpeed = radius * 0.45f + Random.nextFloat() * 1.2f
        return Snowflake(
            x = Random.nextFloat() * w,
            y = if (randomY) Random.nextFloat() * h else -radius * 2f,
            radius = radius,
            fallSpeed = fallSpeed,
            vx = Random.nextFloat() * 1.4f - 0.7f,
            vy = 0f,
            alpha = Random.nextInt(140, 256)
        )
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_GYROSCOPE) return

        val rx = event.values[0] // вращение вокруг X
        val ry = event.values[1] // вращение вокруг Y
        val rz = event.values[2] // вращение вокруг Z

        // Отсекаем мелкий шум в покое и добавляем боковой ветер + тряску
        val tiltX = if (abs(ry) > 0.08f) -ry * 3.5f else 0f
        val spinZ = if (abs(rz) > 0.08f) -rz * 2.2f else 0f
        val shakeMagnitude = (abs(rx) + abs(ry) + abs(rz))

        gyroWindX = (gyroWindX * 0.85f) + ((tiltX + spinZ) * 0.15f)
        if (shakeMagnitude > 0.6f) {
            gyroShakeBoost = (shakeMagnitude * 2.2f).coerceAtMost(14f)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return

        // 1. Задний фон
        bgBitmap?.let { canvas.drawBitmap(it, null, screenRect, null) }
            ?: canvas.drawColor(Color.parseColor("#121212"))

        // 2. Обновляем и рисуем снежинки
        updateSnowflakes()
        for (flake in snowflakes) {
            snowPaint.alpha = flake.alpha
            canvas.drawCircle(flake.x, flake.y, flake.radius, snowPaint)
        }

        postInvalidateOnAnimation()
    }

    private fun updateSnowflakes() {
        // Постепенно затухает импульс тряски
        gyroShakeBoost *= 0.92f

        for (flake in snowflakes) {
            // Добавляем случайное дрожание при тряске гироскопом
            val jitterX = if (gyroShakeBoost > 0.2f) {
                (Random.nextFloat() * 2f - 1f) * gyroShakeBoost
            } else {
                Random.nextFloat() * 0.4f - 0.2f
            }

            val jitterY = if (gyroShakeBoost > 0.2f) {
                (Random.nextFloat() * 2f - 1f) * (gyroShakeBoost * 0.7f)
            } else {
                0f
            }

            flake.vx = (flake.vx * 0.92f) + (gyroWindX * 0.08f) + (jitterX * 0.25f)
            flake.vy = (flake.vy * 0.88f) + jitterY

            flake.x += flake.vx
            flake.y += flake.fallSpeed + flake.vy + (gyroShakeBoost * 0.25f)

            // Заворачиваем снежинки по горизонтали, чтобы не пропадали за краем
            if (flake.x < -flake.radius) flake.x = width + flake.radius
            else if (flake.x > width + flake.radius) flake.x = -flake.radius

            // Если снежинка улетела за нижний край — возвращаем наверх
            if (flake.y > height + flake.radius * 2f) {
                val fresh = createSnowflake(width, height, randomY = false)
                flake.x = fresh.x
                flake.y = fresh.y
                flake.radius = fresh.radius
                flake.fallSpeed = fresh.fallSpeed
                flake.vx = gyroWindX * 0.3f
                flake.vy = 0f
                flake.alpha = fresh.alpha
            }
        }
    }
}
