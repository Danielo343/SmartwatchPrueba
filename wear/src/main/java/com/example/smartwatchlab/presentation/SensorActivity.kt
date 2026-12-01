package com.example.smartwatchlab.presentation


import android.Manifest
import android.content.pm.PackageManager
import android.hardware.*
import android.os.Build
import android.os.Bundle
import com.example.smartwatchlab.R
import com.example.smartwatchlab.shared.LabActivity
import java.util.Locale

class SensorActivity : LabActivity(), SensorEventListener {
    private lateinit var manager: SensorManager
    private var selected = Sensor.TYPE_ACCELEROMETER
    private var activeSensor: Sensor? = null
    private var lastUpdate = 0L
    private val heartPermission get() = if (Build.VERSION.SDK_INT >= 36)
        "android.permission.health.READ_HEART_RATE" else Manifest.permission.BODY_SENSORS
    private val labels = mapOf(
        Sensor.TYPE_ACCELEROMETER to "Acelerómetro · m/s²",
        Sensor.TYPE_LINEAR_ACCELERATION to "Aceleración lineal · m/s²",
        Sensor.TYPE_GYROSCOPE to "Giroscopio · rad/s",
        Sensor.TYPE_MAGNETIC_FIELD to "Campo magnético · μT",
        Sensor.TYPE_LIGHT to "Luz · lx", Sensor.TYPE_PRESSURE to "Presión · hPa",
        Sensor.TYPE_HEART_RATE to "Frecuencia cardiaca · lpm")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(R.layout.sensors); back()
        manager = getSystemService(SENSOR_SERVICE) as SensorManager
        selected = savedInstanceState?.getInt("selected", selected) ?: selected
        mapOf(R.id.accelerometer to Sensor.TYPE_ACCELEROMETER,
            R.id.linear to Sensor.TYPE_LINEAR_ACCELERATION, R.id.gyro to Sensor.TYPE_GYROSCOPE,
            R.id.magnetic to Sensor.TYPE_MAGNETIC_FIELD, R.id.light to Sensor.TYPE_LIGHT,
            R.id.pressure to Sensor.TYPE_PRESSURE, R.id.heart to Sensor.TYPE_HEART_RATE).forEach { (id, type) ->
            button(id) { selected = type; startSensor(true); findViewById<android.widget.ScrollView>(R.id.scroll).smoothScrollTo(0, 0) }
        }
    }
    private fun startSensor(askPermission: Boolean) {
        manager.unregisterListener(this)
        activeSensor = null; lastUpdate = 0
        text(R.id.lectura, "—")
        val sensor = manager.getDefaultSensor(selected)
        if (sensor == null) { text(R.id.sensor_estado, "${labels[selected]}\nNo disponible en este dispositivo"); return }
        if (selected == Sensor.TYPE_HEART_RATE && checkSelfPermission(heartPermission) != PackageManager.PERMISSION_GRANTED) {
            text(R.id.sensor_estado, "Se necesita permiso para leer la frecuencia cardiaca")
            if (askPermission) requestPermissions(arrayOf(heartPermission), 30)
            return
        }
        try {
            if (manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)) {
                activeSensor = sensor
                text(R.id.sensor_estado, "${labels[selected]}\nEsperando lectura…")
            } else text(R.id.sensor_estado, "No se pudo iniciar este sensor")
        } catch (_: SecurityException) { text(R.id.sensor_estado, "Permiso del sensor no disponible") }
    }
    override fun onSensorChanged(event: SensorEvent) {
        if (activeSensor?.type != event.sensor.type || event.timestamp - lastUpdate < 200_000_000L) return
        lastUpdate = event.timestamp
        text(R.id.sensor_estado, labels[selected] ?: "Sensor")
        if (selected == Sensor.TYPE_HEART_RATE && (event.values[0] <= 0 || event.accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE)) {
            text(R.id.lectura, "Esperando una lectura válida…"); return
        }
        val axes = arrayOf("X", "Y", "Z")
        val value = if (event.values.size >= 3 && selected in listOf(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_LINEAR_ACCELERATION, Sensor.TYPE_GYROSCOPE, Sensor.TYPE_MAGNETIC_FIELD))
            (0..2).joinToString("\n") { "${axes[it]}  ${String.format(Locale.getDefault(), "%.2f", event.values[it])}" }
            else String.format(Locale.getDefault(), "%.1f", event.values[0])
        text(R.id.lectura, value)
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    override fun onResume() { super.onResume(); startSensor(false) }
    override fun onPause() { manager.unregisterListener(this); activeSensor = null; super.onPause() }
    override fun onSaveInstanceState(outState: Bundle) { outState.putInt("selected", selected); super.onSaveInstanceState(outState) }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 30) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startSensor(false)
            else text(R.id.sensor_estado, "Permiso denegado. Actívalo en Ajustes para usar este sensor.")
        }
    }
}
