package com.example.smartwatchlab.shared


import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import java.text.DateFormat
import java.util.Date

class MessageService : WearableListenerService() {
    override fun onMessageReceived(event: MessageEvent) {
        if (event.path != PATH || event.data.size > 4096) return
        val message = String(event.data, Charsets.UTF_8).take(500)
        val prefs = getSharedPreferences("messages", MODE_PRIVATE)
        val time = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date())
        val old = prefs.getString("inbox", "").orEmpty()
        prefs.edit().putString("inbox", ("$time · $message\n\n" + old).take(4000)).apply()
    }
    companion object { const val PATH = "/smartlab/message" }
}
