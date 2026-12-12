package com.example.myandroidapp

import android.content.Context
import android.graphics.*
import android.hardware.*
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
import kotlin.random.Random

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sm: SensorManager
    private var gyro: Sensor? = null
    private lateinit var view: SnowView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sm = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gyro = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        view = SnowView(this)
        setContentView(view)
    }

    override fun onResume() {
        super.onResume()
        gyro?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    override fun onPause() {
        super.onPause()
        sm.unregisterListener(this)
    }

    override fun onSensorChanged(e: SensorEvent?) {
        e ?: return
        view.shake = (view.shake + (abs(e.values[0]) + abs(e.values[1]) + abs(e.values[2])) * 1.5f)
            .coerceAtMost(20f)
        view.wind = (e.values[1] * -4f).coerceIn(-12f, 12f)
    }

    override fun onAccuracyChanged(s: Sensor?, a: Int) = Unit
}

private class SnowView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private var bg: Bitmap? = null
    private val flakes = FloatArray(60 * 3) { i -> // [x, y, speed] на каждую снежинку
        when (i % 3) {
            0 -> Random.nextFloat() * 1080f
            1 -> Random.nextFloat() * 1920f
            else -> Random.nextFloat() * 4f + 2f
        }
    }
    var wind = 0f
    var shake = 0f

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        if (w > 0 && h > 0 && bg == null) {
            val raw = BitmapFactory.decodeResource(resources, R.drawable.pong_bg)
            bg = Bitmap.createScaledBitmap(raw, w, h, true)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        bg?.let { canvas.drawBitmap(it, 0f, 0f, null) } ?: canvas.drawColor(Color.BLACK)

        shake *= 0.92f
        for (i in flakes.indices step 3) {
            val jitterX = if (shake > 0.3f) (Random.nextFloat() - 0.5f) * shake * 2f else 0f
            val jitterY = if (shake > 0.3f) (Random.nextFloat() - 0.5f) * shake else 0f

            flakes[i] = (flakes[i] + wind + jitterX + width) % width
            flakes[i + 1] += flakes[i + 2] + jitterY
            if (flakes[i + 1] > height) flakes[i + 1] = -10f

            canvas.drawCircle(flakes[i], flakes[i + 1], 7f, paint)
        }
        postInvalidateOnAnimation()
    }
}
