package com.example.smartwatchlab.presentation


import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.smartwatchlab.R
import com.example.smartwatchlab.shared.*

class MainActivity : LabActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(R.layout.activity_main)
        button(R.id.saludar) { Toast.makeText(this, "¡Hola desde tu smartwatch!", Toast.LENGTH_SHORT).show() }
        button(R.id.segunda) { startActivity(Intent(this, Prueba::class.java)) }
        button(R.id.hardware) { startActivity(Intent(this, Prueba::class.java).putExtra("hardware", true)) }
        button(R.id.sensores) { startActivity(Intent(this, SensorActivity::class.java)) }
        button(R.id.conexion) { startActivity(Intent(this, LinkActivity::class.java)) }
        button(R.id.http) { startActivity(Intent(this, HttpActivity::class.java)) }
    }
}
