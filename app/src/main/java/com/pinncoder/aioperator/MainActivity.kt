package com.pinncoder.aioperator

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OperatorScreen() }
    }
}

@Composable
private fun OperatorScreen() {
    val context = LocalContext.current
    var heard by remember { mutableStateOf("Belum ada perintah") }
    var status by remember { mutableStateOf("Siap. Tekan tombol lalu bicara.") }
    var listening by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeech(context, { heard = it; status = routeCommand(it) }, { status = it }, { listening = it })
        else status = "Izin mikrofon ditolak."
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("AI Operator", style = MaterialTheme.typography.headlineLarge)
                Text("Prototype asisten HP berbasis perintah suara.")
                Text("Perintah terakhir:", style = MaterialTheme.typography.titleMedium)
                Text(heard, style = MaterialTheme.typography.bodyLarge)
                Text(status)
                Button(onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        startSpeech(context, { heard = it; status = routeCommand(it) }, { status = it }, { listening = it })
                    } else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }, enabled = !listening) {
                    Text(if (listening) "Mendengarkan…" else "🎙 Bicara")
                }
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }) { Text("Aktifkan Accessibility Service") }
                Text("Tahap sekarang: speech-to-text + kerangka observasi UI. AI planner dan eksekutor aksi masih tahap berikutnya.")
            }
        }
    }
}

private fun routeCommand(command: String): String {
    val text = command.lowercase(Locale.ROOT)
    return when {
        "buka youtube" in text -> "Perintah dikenali: buka YouTube. Eksekusi aplikasi belum dipasang."
        "buka capcut" in text -> "Perintah dikenali: buka CapCut. Eksekusi aplikasi belum dipasang."
        "edit video" in text -> "Perintah dikenali: edit video. Perlu AI planner dan langkah UI yang aman."
        else -> "Perintah diterima. Belum ada aksi otomatis untuk: $command"
    }
}

private fun startSpeech(
    context: android.content.Context,
    onText: (String) -> Unit,
    onStatus: (String) -> Unit,
    onListening: (Boolean) -> Unit
) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        onStatus("Speech recognition tidak tersedia di perangkat ini.")
        return
    }
    val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Ucapkan perintah")
    }
    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) { onStatus("Silakan bicara…"); onListening(true) }
        override fun onBeginningOfSpeech() { onStatus("Mendengarkan…") }
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() { onStatus("Memproses suara…") }
        override fun onError(error: Int) { onStatus("Speech error ($error). Coba lagi."); onListening(false); recognizer.destroy() }
        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val result = matches?.firstOrNull()
            if (result != null) onText(result) else onStatus("Suara belum dikenali.")
            onListening(false)
            recognizer.destroy()
        }
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })
    onListening(true)
    recognizer.startListening(intent)
}
