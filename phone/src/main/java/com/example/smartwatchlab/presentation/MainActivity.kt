package com.example.smartwatchlab.presentation


import android.content.Intent
import android.os.Bundle
import com.example.smartwatchlab.R
import com.example.smartwatchlab.shared.*

class MainActivity : LabActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(R.layout.activity_main)
        button(R.id.conexion) { startActivity(Intent(this, LinkActivity::class.java)) }
        button(R.id.http) { startActivity(Intent(this, HttpActivity::class.java)) }
    }
}
