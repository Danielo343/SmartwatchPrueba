package com.example.smartwatchlab.presentation


import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.*
import android.view.View
import com.example.smartwatchlab.R
import com.example.smartwatchlab.shared.LabActivity
import java.io.File

class Prueba : LabActivity() {
    private var player: MediaPlayer? = null
    private var recorder: MediaRecorder? = null
    private val handler = Handler(Looper.getMainLooper())
    private val stopRecording = Runnable { finishRecording() }
    private val recordingFile get() = File(cacheDir, "voz.m4a")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(R.layout.prueba)
        back()
        if (!intent.getBooleanExtra("hardware", false)) {
            listOf(R.id.vibrar, R.id.audio, R.id.grabar, R.id.escuchar, R.id.estado)
                .forEach { findViewById<View>(it).visibility = View.GONE }
        } else text(R.id.texto, "Prueba el hardware de tu reloj")
        button(R.id.vibrar) {
            val vibrator = if (Build.VERSION.SDK_INT >= 31) getSystemService(VibratorManager::class.java).defaultVibrator
                else @Suppress("DEPRECATION") (getSystemService(VIBRATOR_SERVICE) as Vibrator)
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                text(R.id.estado, "Vibración de 500 ms enviada")
            } else text(R.id.estado, "Este dispositivo no tiene vibrador")
        }
        button(R.id.audio) { play(false) }
        button(R.id.grabar) {
            if (recorder != null) finishRecording()
            else if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
                requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 20)
            else record()
        }
        button(R.id.escuchar) { play(true) }
    }
    private fun play(voice: Boolean) {
        if (recorder != null) { text(R.id.estado, "Termina la grabación primero"); return }
        if (voice && !recordingFile.exists()) { text(R.id.estado, "Graba tu voz primero"); return }
        player?.release()
        player = null
        try {
            val media = if (voice) MediaPlayer().apply { setDataSource(recordingFile.absolutePath); prepare() }
                else MediaPlayer.create(this, R.raw.sonido) ?: error("Audio no disponible")
            player = media
            media.setOnCompletionListener { it.release(); player = null; text(R.id.estado, "Reproducción terminada") }
            media.setOnErrorListener { mp, _, _ -> mp.release(); player = null; text(R.id.estado, "No se pudo reproducir el audio"); true }
            media.start()
            text(R.id.estado, "Reproduciendo…")
        } catch (e: Exception) { player?.release(); player = null; text(R.id.estado, "Audio no disponible: ${e.localizedMessage}") }
    }
    @Suppress("DEPRECATION")
    private fun record() {
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)) {
            text(R.id.estado, "Este dispositivo no tiene micrófono"); return
        }
        player?.release(); player = null
        val media = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(this) else MediaRecorder()
        recorder = media
        try {
            media.setAudioSource(MediaRecorder.AudioSource.MIC)
            media.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            media.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            media.setOutputFile(recordingFile.absolutePath)
            media.prepare(); media.start()
            text(R.id.grabar, "Detener grabación")
            text(R.id.estado, "Grabando 5 segundos…")
            handler.postDelayed(stopRecording, 5000)
        } catch (e: Exception) {
            media.release(); recorder = null; recordingFile.delete()
            text(R.id.estado, "No se pudo grabar: ${e.localizedMessage}")
        }
    }
    private fun finishRecording() {
        handler.removeCallbacks(stopRecording)
        val media = recorder ?: return
        recorder = null
        try { media.stop(); text(R.id.estado, "Grabación guardada en este dispositivo") }
        catch (_: RuntimeException) { recordingFile.delete(); text(R.id.estado, "Grabación demasiado breve") }
        finally { media.release(); text(R.id.grabar, "Grabar voz · 5 s") }
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 20) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) record()
            else text(R.id.estado, "Permiso de micrófono denegado. Puedes activarlo en Ajustes.")
        }
    }
    override fun onStop() {
        finishRecording()
        player?.release(); player = null
        super.onStop()
    }
}
