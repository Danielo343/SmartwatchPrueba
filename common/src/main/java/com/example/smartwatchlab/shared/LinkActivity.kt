package com.example.smartwatchlab.shared


import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import com.google.android.gms.wearable.Wearable
import com.example.smartwatchlab.R

class LinkActivity : LabActivity(), SharedPreferences.OnSharedPreferenceChangeListener {
    private val prefs by lazy { getSharedPreferences("messages", MODE_PRIVATE) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(R.layout.link); back()
        button(R.id.buscar) { discover(false) }
        button(R.id.enviar) { discover(true) }
    }
    private fun discover(send: Boolean) {
        val message = findViewById<EditText>(R.id.mensaje).text.toString().trim()
        if (send && message.isEmpty()) { text(R.id.estado, "Escribe un mensaje primero"); return }
        findViewById<Button>(R.id.enviar).isEnabled = false
        text(R.id.estado, "Buscando dispositivos…")
        Wearable.getNodeClient(this).connectedNodes.addOnSuccessListener(this) { nodes ->
            if (nodes.isEmpty()) {
                text(R.id.estado, "Sin dispositivos conectados. Vincula el reloj y abre SmartLab en ambos.")
                findViewById<Button>(R.id.enviar).isEnabled = true
            } else if (!send) {
                text(R.id.estado, "Conectado: ${nodes.joinToString { it.displayName }}")
                findViewById<Button>(R.id.enviar).isEnabled = true
            } else {
                var pending = nodes.size
                var successes = 0
                nodes.forEach { node ->
                    Wearable.getMessageClient(this).sendMessage(node.id, MessageService.PATH, message.toByteArray(Charsets.UTF_8))
                        .addOnCompleteListener(this) { task ->
                            if (task.isSuccessful) successes++
                            pending--
                            if (pending == 0) {
                                text(R.id.estado, if (successes == nodes.size) "Mensaje enviado a $successes dispositivo(s)" else "Enviado a $successes de ${nodes.size}. Revisa la conexión.")
                                findViewById<Button>(R.id.enviar).isEnabled = true
                            }
                        }
                }
            }
        }.addOnFailureListener(this) { e ->
            text(R.id.estado, "No se pudo conectar: ${e.localizedMessage}")
            findViewById<Button>(R.id.enviar).isEnabled = true
        }
    }
    private fun refresh() { text(R.id.inbox, prefs.getString("inbox", null) ?: "Sin mensajes recibidos") }
    override fun onResume() {
        super.onResume(); prefs.registerOnSharedPreferenceChangeListener(this); refresh()
        findViewById<Button>(R.id.enviar).isEnabled = true
    }
    override fun onPause() { prefs.unregisterOnSharedPreferenceChangeListener(this); super.onPause() }
    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) { if (key == "inbox") refresh() }
}
