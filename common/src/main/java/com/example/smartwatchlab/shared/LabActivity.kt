package com.example.smartwatchlab.shared


import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.smartwatchlab.R

open class LabActivity : ComponentActivity() {
    val isWatch: Boolean get() = packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH)
    fun screen(layout: Int) {
        setContentView(layout)
        if (!isWatch) {
            val content = findViewById<View>(R.id.content)
            val p = (24 * resources.displayMetrics.density).toInt()
            content.setPadding(p, p, p, p)
            findViewById<View>(R.id.scroll).setOnApplyWindowInsetsListener { v, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                insets
            }
        }
    }
    fun button(id: Int, action: () -> Unit) { findViewById<Button>(id).setOnClickListener { action() } }
    fun text(id: Int, value: String) { findViewById<TextView>(id).text = value }
    fun back() { button(R.id.volver) { finish() } }
}
