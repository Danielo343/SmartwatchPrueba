package com.example.smartwatchlab.shared


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import com.example.smartwatchlab.R
import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class HttpActivity : LabActivity() {
    private val client = OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build()
    private var call: Call? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(R.layout.http); back()
        button(R.id.get) { request(false) }
        button(R.id.post) { request(true) }
    }
    private fun busy(value: Boolean) { listOf(R.id.get, R.id.post).forEach { findViewById<Button>(it).isEnabled = !value } }
    private fun request(post: Boolean) {
        val raw = findViewById<EditText>(R.id.url).text.toString().trim().trimEnd('/')
        val base = raw.toHttpUrlOrNull()
        if (base == null || base.scheme != "https") { text(R.id.resultado, "Escribe una URL HTTPS válida"); return }
        val url = base.newBuilder().addPathSegment(if (post) "post" else "get").build()
        val builder = Request.Builder().url(url)
        if (post) {
            val origin = if (isWatch) "reloj" else "celular"
            val json = """{"mensaje":"Hola desde SmartLab","origen":"$origin"}"""
            builder.post(json.toRequestBody("application/json; charset=utf-8".toMediaType()))
        }
        busy(true); text(R.id.resultado, "Consultando…")
        call = client.newCall(builder.build()).also { it.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (!call.isCanceled()) show("No se pudo completar la petición: ${e.localizedMessage}")
            }
            override fun onResponse(call: Call, response: Response) {
                try {
                    response.use {
                        val body = response.peekBody(8192).string()
                        show("HTTP ${response.code}\n${if (response.isSuccessful) "Petición correcta" else "El servidor devolvió un error"}\n\n${body.take(3000)}")
                    }
                } catch (e: IOException) { if (!call.isCanceled()) show("Error al leer la respuesta: ${e.localizedMessage}") }
            }
        }) }
    }
    private fun show(value: String) { runOnUiThread { if (!isFinishing && !isDestroyed) { busy(false); text(R.id.resultado, value) } } }
    override fun onDestroy() { call?.cancel(); client.dispatcher.executorService.shutdown(); client.connectionPool.evictAll(); super.onDestroy() }
}
