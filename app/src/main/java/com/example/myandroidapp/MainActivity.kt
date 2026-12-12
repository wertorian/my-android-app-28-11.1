package com.example.myandroidapp
import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null
    private lateinit var textStatus: TextView
    private lateinit var textValues: TextView
    private lateinit var marker: View
    private lateinit var arena: FrameLayout
    private var offsetX = 0f
    private var offsetY = 0f
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        textStatus = TextView(this).apply {
            text = if (gyroscope != null) "Гироскоп найден" else "Гироскоп отсутствует на устройстве"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER }
        textValues = TextView(this).apply {
            text = "X: 0.00 | Y: 0.00 | Z: 0.00 рад/с"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER }
        val infoPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 24)
            addView(textStatus)
            addView(textValues) }
        marker = View(this).apply {
            setBackgroundColor(Color.parseColor("#448AFF"))
            layoutParams = FrameLayout.LayoutParams(90, 90, Gravity.CENTER)
        }
        arena = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(marker) }
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            addView(infoPanel)
            addView(arena) }
        setContentView(rootLayout) }
    override fun onResume() {
        super.onResume()
        gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) } }
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this) }
    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_GYROSCOPE) return
        val rx = event.values[0] // вращение вокруг оси X (наклон вперед/назад)
        val ry = event.values[1] // вращение вокруг оси Y (наклон влево/вправо)
        val rz = event.values[2] // вращение вокруг оси Z (поворот в плоскости экрана)
        textValues.text = String.format(
            "X: %.2f | Y: %.2f | Z: %.2f рад/с", rx, ry, rz)
        // Отсекаем мелкий шум датчика в состоянии покоя
        val stepX = if (abs(ry) > 0.05f) -ry * 18f else 0f
        val stepY = if (abs(rx) > 0.05f) -rx * 18f else 0f
        val maxX = ((arena.width - marker.width) / 2f).coerceAtLeast(0f)
        val maxY = ((arena.height - marker.height) / 2f).coerceAtLeast(0f)
        offsetX = (offsetX + stepX).coerceIn(-maxX, maxX)
        offsetY = (offsetY + stepY).coerceIn(-maxY, maxY)
        marker.translationX = offsetX
        marker.translationY = offsetY
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // При необходимости можно отслеживать точность датчика (SensorManager.SENSOR_STATUS_*)
    }
}package com.example.myandroidapp
import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null
    private lateinit var textStatus: TextView
    private lateinit var textValues: TextView
    private lateinit var marker: View
    private lateinit var arena: FrameLayout
    private var offsetX = 0f
    private var offsetY = 0f
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        textStatus = TextView(this).apply {
            text = if (gyroscope != null) "Гироскоп найден" else "Гироскоп отсутствует на устройстве"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER }
        textValues = TextView(this).apply {
            text = "X: 0.00 | Y: 0.00 | Z: 0.00 рад/с"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER }
        val infoPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 24)
            addView(textStatus)
            addView(textValues) }
        marker = View(this).apply {
            setBackgroundColor(Color.parseColor("#448AFF"))
            layoutParams = FrameLayout.LayoutParams(90, 90, Gravity.CENTER)
        }
        arena = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(marker) }
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            addView(infoPanel)
            addView(arena) }
        setContentView(rootLayout) }
    override fun onResume() {
        super.onResume()
        gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) } }
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this) }
    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_GYROSCOPE) return
        val rx = event.values[0] // вращение вокруг оси X (наклон вперед/назад)
        val ry = event.values[1] // вращение вокруг оси Y (наклон влево/вправо)
        val rz = event.values[2] // вращение вокруг оси Z (поворот в плоскости экрана)
        textValues.text = String.format(
            "X: %.2f | Y: %.2f | Z: %.2f рад/с", rx, ry, rz)
        // Отсекаем мелкий шум датчика в состоянии покоя
        val stepX = if (abs(ry) > 0.05f) -ry * 18f else 0f
        val stepY = if (abs(rx) > 0.05f) -rx * 18f else 0f
        val maxX = ((arena.width - marker.width) / 2f).coerceAtLeast(0f)
        val maxY = ((arena.height - marker.height) / 2f).coerceAtLeast(0f)
        offsetX = (offsetX + stepX).coerceIn(-maxX, maxX)
        offsetY = (offsetY + stepY).coerceIn(-maxY, maxY)
        marker.translationX = offsetX
        marker.translationY = offsetY
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // При необходимости можно отслеживать точность датчика (SensorManager.SENSOR_STATUS_*)
    }
}
